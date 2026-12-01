import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { VersementService } from '../../core/services/versement.service';
import { CreerRubriqueOptionDto, RubriqueOption } from '../../core/models/versement.model';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

interface OptionEtendue extends RubriqueOption {
  enEdition?: boolean;
  commentaireEdite?: string;
  enSauvegarde?: boolean;
}

@Component({
  selector: 'app-rubriques-gestion',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, TranslatePipe],
  templateUrl: './rubriques-gestion.component.html'
})
export class RubriquesGestionComponent implements OnInit {
  private readonly versementService = inject(VersementService);
  private readonly router = inject(Router);
  readonly translationService = inject(TranslationService);

  options: OptionEtendue[] = [];
  filtreType: 'TOUS' | 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT' = 'TOUS';

  enChargement = false;
  enCoursAjout = false;
  messageSucces = '';
  messageErreur = '';

  // Formulaire d'ajout
  dropdownTypeOuvert = false;
  nouveauType: 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT' = 'ACTION_SOCIALE';
  nouveauTitre = '';
  nouvelleDescription = '';

  readonly typesRubriques: { valeur: 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT'; libelle: string; icon: string; badgeClass: string; desc: string }[] = [
    { valeur: 'ACTION_SOCIALE', libelle: 'Action Sociale', icon: 'diversity_1', badgeClass: 'bg-pink-100 text-pink-700', desc: 'Naissance, Mariage, Décès' },
    { valeur: 'ACTION_CARITATIVE', libelle: 'Action Caritative', icon: 'volunteer_activism', badgeClass: 'bg-emerald-100 text-emerald-800', desc: 'Dons orphelinats, aide aux malades' },
    { valeur: 'EVENEMENT', libelle: 'Événement', icon: 'celebration', badgeClass: 'bg-purple-100 text-purple-700', desc: 'Fête de fin d\'année, Anniversaire' }
  ];

  get estConnecte(): boolean {
    return this.versementService.estConnecte();
  }

  deconnecter(): void {
    this.versementService.deconnecter();
    this.router.navigate(['/connexion']);
  }

  selectionnerType(type: 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT'): void {
    this.nouveauType = type;
    this.dropdownTypeOuvert = false;
  }

  ngOnInit(): void {
    this.chargerOptions();
  }

  chargerOptions(): void {
    this.enChargement = true;
    this.versementService.listerRubriquesOptions(true).subscribe({
      next: (data) => {
        this.options = data.map(o => ({ ...o, enEdition: false, commentaireEdite: o.description }));
        this.enChargement = false;
      },
      error: (err) => {
        console.error('Erreur chargement options:', err);
        this.enChargement = false;
      }
    });
  }

  get optionsFiltrees(): OptionEtendue[] {
    if (this.filtreType === 'TOUS') {
      return this.options;
    }
    return this.options.filter(o => o.typeRubrique === this.filtreType);
  }

  editerCommentaire(opt: OptionEtendue): void {
    opt.enEdition = true;
    opt.commentaireEdite = opt.description || '';
  }

  annulerEdition(opt: OptionEtendue): void {
    opt.enEdition = false;
  }

  sauvegarderCommentaire(opt: OptionEtendue): void {
    if (!opt.id) return;
    opt.enSauvegarde = true;
    this.versementService.modifierRubriqueOption(opt.id, {
      typeRubrique: opt.typeRubrique,
      titre: opt.titre,
      description: opt.commentaireEdite?.trim() || undefined
    }).subscribe({
      next: (res) => {
        opt.description = res.description;
        opt.enEdition = false;
        opt.enSauvegarde = false;
        this.messageSucces = `Commentaire pour « ${opt.titre} » mis à jour !`;
        setTimeout(() => this.messageSucces = '', 3000);
      },
      error: () => {
        opt.enSauvegarde = false;
        this.messageErreur = 'Erreur lors de la modification du commentaire.';
        setTimeout(() => this.messageErreur = '', 3000);
      }
    });
  }

  ajouterOption(): void {
    if (!this.nouveauTitre.trim()) {
      return;
    }
    this.enCoursAjout = true;
    this.messageSucces = '';
    this.messageErreur = '';

    const dto: CreerRubriqueOptionDto = {
      typeRubrique: this.nouveauType,
      titre: this.nouveauTitre.trim(),
      description: this.nouvelleDescription.trim() || undefined
    };

    this.versementService.creerRubriqueOption(dto).subscribe({
      next: (creee) => {
        this.enCoursAjout = false;
        this.messageSucces = `Option « ${creee.titre} » ajoutée avec succès !`;
        this.nouveauTitre = '';
        this.nouvelleDescription = '';
        this.chargerOptions();
        setTimeout(() => this.messageSucces = '', 4000);
      },
      error: (err) => {
        this.enCoursAjout = false;
        this.messageErreur = err?.error?.message || 'Erreur lors de l\'ajout de l\'option.';
        setTimeout(() => this.messageErreur = '', 4000);
      }
    });
  }

  supprimer(opt: OptionEtendue): void {
    if (!opt.id) {
      this.options = this.options.filter(o => o !== opt);
      return;
    }
    if (confirm(`Confirmez-vous la suppression de l'option « ${opt.titre} » ?`)) {
      this.versementService.supprimerRubriqueOption(opt.id).subscribe({
        next: () => {
          this.options = this.options.filter(o => o.id !== opt.id);
          this.messageSucces = `Option « ${opt.titre} » supprimée.`;
          setTimeout(() => this.messageSucces = '', 3000);
        },
        error: () => {
          this.messageErreur = 'Impossible de supprimer cette option.';
          setTimeout(() => this.messageErreur = '', 3000);
        }
      });
    }
  }

  getBadgeColor(type: string): string {
    switch (type) {
      case 'ACTION_SOCIALE':
        return 'bg-pink-100 text-pink-700';
      case 'ACTION_CARITATIVE':
        return 'bg-emerald-100 text-emerald-800';
      case 'EVENEMENT':
        return 'bg-purple-100 text-purple-700';
      default:
        return 'bg-surface-container text-on-surface-variant';
    }
  }

  getIcon(type: string): string {
    switch (type) {
      case 'ACTION_SOCIALE':
        return 'diversity_1';
      case 'ACTION_CARITATIVE':
        return 'volunteer_activism';
      case 'EVENEMENT':
        return 'celebration';
      default:
        return 'sell';
    }
  }

  getLibelleType(type: string): string {
    switch (type) {
      case 'ACTION_SOCIALE':
        return 'Action Sociale';
      case 'ACTION_CARITATIVE':
        return 'Action Caritative';
      case 'EVENEMENT':
        return 'Événement';
      default:
        return type;
    }
  }

  retourner(): void {
    if (window.history.length > 1) {
      window.history.back();
    } else {
      this.router.navigate(['/']);
    }
  }
}
