import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { VersementService } from '../../core/services/versement.service';
import { Pupitre, Versement } from '../../core/models/versement.model';
import { ReceiptModalComponent } from '../../shared/components/receipt-modal/receipt-modal.component';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-cotisations',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ReceiptModalComponent, TranslatePipe],
  templateUrl: './cotisations.component.html'
})
export class CotisationsComponent implements OnInit {
  private readonly versementService = inject(VersementService);
  private readonly route = inject(ActivatedRoute);
  readonly translationService = inject(TranslationService);

  versements: Versement[] = [];
  versementsFiltres: Versement[] = [];
  chargement = true;
  pupitreActif: string = 'TOUS';
  motifActif: string = 'TOUS';
  recuSelectionne: Versement | null = null;

  dateDebut: string = '';
  dateFin: string = '';

  readonly pupitres = ['Soprano', 'Alto', 'Ténor', 'Basse', 'Maestro', 'Ami / Bienfaiteur'];

  readonly motifsPredefinis = [
    { code: 'COTISATION', libelle: 'Cotisation' },
    { code: 'DON_LIBRE', libelle: 'Don Libre' },
    { code: 'CONCERT', libelle: 'Concert' },
    { code: 'UNIFORME', libelle: 'Uniforme & Tenue' },
    { code: 'PROJET', libelle: 'Projet Spécial' },
    { code: 'AUTRE', libelle: 'Autre' }
  ];

  get motifsDisponibles(): { code: string; libelle: string }[] {
    const map = new Map<string, string>();
    this.motifsPredefinis.forEach(m => map.set(m.code, this.translationService.tMotif(m.code, m.libelle)));
    this.versements.forEach(v => {
      if (v.motif && !map.has(v.motif)) {
        map.set(v.motif, this.translationService.tMotif(v.motif, v.motifLibelle || v.motif));
      }
    });
    return Array.from(map.entries()).map(([code, libelle]) => ({ code, libelle }));
  }

  ngOnInit(): void {
    this.verifierReferenceEtAfficherRecu();
    this.route.queryParams.subscribe(() => {
      this.verifierReferenceEtAfficherRecu();
    });
    this.chargerDonnees();
  }

  private verifierReferenceEtAfficherRecu(): void {
    let refTrouvee: string | null = null;

    if (typeof window !== 'undefined' && window.location?.href) {
      const urlMatch = window.location.href.match(/CSR-\d{4}-\d+/i);
      if (urlMatch) {
        refTrouvee = urlMatch[0];
      }
    }

    if (!refTrouvee) {
      const qp = this.route.snapshot.queryParams;
      refTrouvee = qp['reference'] || qp['ref'] || qp['order_id'] || qp['versementRef'] || qp['simulated_ref'] || qp['id'] || null;
      if (refTrouvee) {
        refTrouvee = refTrouvee.split('?')[0].split('&')[0].trim();
      }
    }

    if (!refTrouvee && typeof window !== 'undefined') {
      try {
        const savedRef = localStorage.getItem('salve_dernier_versement_ref');
        const savedTime = localStorage.getItem('salve_dernier_versement_time');
        if (savedRef && savedTime) {
          const ageMinutes = (Date.now() - parseInt(savedTime, 10)) / (1000 * 60);
          if (ageMinutes < 20) {
            refTrouvee = savedRef;
          }
        }
      } catch {}
    }

    if (refTrouvee) {
      this.versementService.verifierPaiement(refTrouvee).subscribe({
        next: (v) => {
          if (v) {
            this.recuSelectionne = v;
            this.chargerDonnees();
          }
        },
        error: () => {
          this.versementService.obtenirParReference(refTrouvee!).subscribe({
            next: (v) => {
              if (v) this.recuSelectionne = v;
            }
          });
        }
      });
    }
  }

  chargerDonnees(): void {
    this.chargement = true;
    this.versementService.listerVersements(undefined, undefined, 'VALIDE').subscribe({
      next: (data) => {
        this.versements = (data || []).filter(v => v.statut === 'VALIDE');
        this.appliquerFiltre();
        this.chargement = false;
      },
      error: () => {
        this.versements = [];
        this.appliquerFiltre();
        this.chargement = false;
      }
    });
  }

  filtrerPupitre(pupitre: string): void {
    this.pupitreActif = pupitre;
    this.appliquerFiltre();
  }

  filtrerMotif(motif: string): void {
    this.motifActif = motif;
    this.appliquerFiltre();
  }

  onChangementDateDebut(): void {
    if (this.dateDebut && this.dateFin && this.dateDebut > this.dateFin) {
      this.dateFin = this.dateDebut;
    }
    this.appliquerFiltre();
  }

  onChangementDateFin(): void {
    if (this.dateDebut && this.dateFin && this.dateFin < this.dateDebut) {
      this.dateDebut = this.dateFin;
    }
    this.appliquerFiltre();
  }

  effacerPeriode(): void {
    this.dateDebut = '';
    this.dateFin = '';
    this.appliquerFiltre();
  }

  getLibelleMotifActif(): string {
    const item = this.motifsDisponibles.find(m => m.code === this.motifActif);
    return item ? item.libelle : this.motifActif;
  }

  get totalCollecteFiltre(): number {
    return this.versementsFiltres
      .filter(v => v.statut === 'VALIDE')
      .reduce((sum, v) => sum + (v.montant || 0), 0);
  }

  get nbVersementsValidesFiltres(): number {
    return this.versementsFiltres.filter(v => v.statut === 'VALIDE').length;
  }

  get totalParMotifFiltres(): { code: string; libelle: string; total: number }[] {
    const totals = new Map<string, number>();
    this.versementsFiltres
      .filter(v => v.statut === 'VALIDE')
      .forEach(v => {
        const key = v.motif || 'AUTRE';
        totals.set(key, (totals.get(key) || 0) + (v.montant || 0));
      });

    return Array.from(totals.entries()).map(([code, total]) => {
      const info = this.motifsDisponibles.find(m => m.code === code);
      return {
        code,
        libelle: info ? info.libelle : code,
        total
      };
    }).sort((a, b) => b.total - a.total);
  }

  appliquerFiltre(): void {
    this.versementsFiltres = this.versements.filter(v => {
      const matchPupitre = this.pupitreActif === 'TOUS' ||
        (v.pupitreLibelle && v.pupitreLibelle.toLowerCase().includes(this.pupitreActif.toLowerCase())) ||
        (v.pupitre && v.pupitre.toLowerCase().includes(this.pupitreActif.toLowerCase())) ||
        (v.nomDonateur && v.nomDonateur.toLowerCase().includes(this.pupitreActif.toLowerCase()));

      const matchMotif = this.motifActif === 'TOUS' ||
        v.motif === this.motifActif ||
        (v.motifLibelle && v.motifLibelle.toLowerCase().includes(this.motifActif.toLowerCase()));

      let matchDate = true;
      if (this.dateDebut && v.dateCreation) {
        if (v.dateCreation.substring(0, 10) < this.dateDebut) matchDate = false;
      }
      if (this.dateFin && v.dateCreation) {
        if (v.dateCreation.substring(0, 10) > this.dateFin) matchDate = false;
      }

      return matchPupitre && matchMotif && matchDate;
    });
  }

  afficherRecu(v: Versement): void {
    this.recuSelectionne = v;
  }

  fermerRecu(): void {
    this.recuSelectionne = null;
    try {
      localStorage.removeItem('salve_dernier_versement_ref');
      localStorage.removeItem('salve_dernier_versement_time');
    } catch {}
    this.chargerDonnees();
  }
}
