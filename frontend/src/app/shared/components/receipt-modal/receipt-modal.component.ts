import { Component, EventEmitter, HostListener, Input, OnDestroy, OnInit, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription, interval } from 'rxjs';
import { Versement } from '../../../core/models/versement.model';
import { VersementService } from '../../../core/services/versement.service';

@Component({
  selector: 'app-receipt-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './receipt-modal.component.html'
})
export class ReceiptModalComponent implements OnInit, OnDestroy {
  @Input() versement: Versement | null = null;
  @Output() fermer = new EventEmitter<void>();

  private readonly versementService = inject(VersementService);
  private pollSub?: Subscription;

  ngOnInit(): void {
    this.demarrerPollingSiEnAttente();
  }

  ngOnDestroy(): void {
    this.arreterPolling();
  }

  @HostListener('window:focus')
  onWindowFocus(): void {
    // Dès que l'utilisateur revient de l'app Wave ou de la page GeniusPay
    if (this.versement && this.versement.statut === 'EN_ATTENTE') {
      this.verifierPaiement();
    }
  }

  fermerModal(): void {
    this.arreterPolling();
    this.fermer.emit();
  }

  estExpire(): boolean {
    if (!this.versement || !this.versement.dateCreation) return false;
    const created = new Date(this.versement.dateCreation).getTime();
    const now = Date.now();
    return (now - created) > (5 * 60 * 1000);
  }

  private demarrerPollingSiEnAttente(): void {
    if (this.versement && this.versement.statut === 'EN_ATTENTE' && !this.estExpire()) {
      this.arreterPolling();
      // Vérification toutes les 2.5 secondes
      this.pollSub = interval(2500).subscribe(() => {
        if (!this.versement || this.versement.statut !== 'EN_ATTENTE' || this.estExpire()) {
          this.arreterPolling();
          return;
        }
        this.verifierPaiement();
      });
    }
  }

  private arreterPolling(): void {
    if (this.pollSub) {
      this.pollSub.unsubscribe();
      this.pollSub = undefined;
    }
  }

  verifierPaiement(): void {
    if (!this.versement) return;
    this.versementService.verifierPaiement(this.versement.reference).subscribe({
      next: (res) => {
        if (res) {
          this.versement = res;
          if (res.statut === 'VALIDE' || res.statut === 'ANNULE') {
            this.arreterPolling();
          }
        }
      },
      error: () => {}
    });
  }

  imprimer(): void {
    window.print();
  }

  partager(): void {
    if (this.versement && navigator.share) {
      navigator.share({
        title: 'Reçu Salve Regina - ' + this.versement.reference,
        text: `Reçu de cotisation/don Salve Regina de ${this.versement.montant} FCFA pour ${this.versement.nomDonateur}. Réf: ${this.versement.reference}`,
        url: window.location.href
      }).catch(() => {});
    } else {
      alert('Reçu copié ! Référence : ' + (this.versement?.reference || ''));
    }
  }
}
