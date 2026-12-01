import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { VersementService } from '../../core/services/versement.service';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-connexion',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslatePipe],
  templateUrl: './connexion.component.html'
})
export class ConnexionComponent implements OnInit {
  private readonly versementService = inject(VersementService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly translationService = inject(TranslationService);

  identifiant = '';
  motDePasse = '';
  afficherMdp = false;
  enChargement = false;
  messageErreur = '';
  returnUrl = '/tresorerie';

  ngOnInit(): void {
    // Si déjà connecté, rediriger directement
    if (this.versementService.estConnecte()) {
      this.router.navigate(['/tresorerie']);
      return;
    }

    // Récupérer le returnUrl s'il a été transmis par le guard
    this.route.queryParams.subscribe(params => {
      if (params['returnUrl']) {
        this.returnUrl = params['returnUrl'];
      }
    });
  }

  seConnecter(): void {
    const id = this.identifiant.trim();
    const mdp = this.motDePasse.trim();

    if (!id || !mdp) {
      this.messageErreur = 'Veuillez saisir votre identifiant et votre mot de passe.';
      return;
    }

    this.enChargement = true;
    this.messageErreur = '';

    this.versementService.seConnecter(id, mdp).subscribe({
      next: (res) => {
        this.enChargement = false;
        if (res.succes) {
          this.router.navigateByUrl(this.returnUrl);
        } else {
          this.messageErreur = res.message || 'Identifiant ou mot de passe incorrect.';
        }
      },
      error: (err) => {
        this.enChargement = false;
        this.messageErreur = err?.error?.message || 'Identifiant ou mot de passe incorrect.';
      }
    });
  }
}
