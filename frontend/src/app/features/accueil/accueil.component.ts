import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { PwaService } from '../../core/services/pwa.service';
import { VersementService } from '../../core/services/versement.service';
import { CreerVersementDto, MotifVersement, OperateurPaiement, Pupitre, RubriqueOption, Versement } from '../../core/models/versement.model';
import { QrModalService } from '../../core/services/qr-modal.service';
import { ReceiptModalComponent } from '../../shared/components/receipt-modal/receipt-modal.component';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-accueil',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ReceiptModalComponent, TranslatePipe],
  templateUrl: './accueil.component.html'
})
export class AccueilComponent implements OnInit {
  readonly pwaService = inject(PwaService);
  private readonly versementService = inject(VersementService);
  private readonly qrModalService = inject(QrModalService);
  private readonly route = inject(ActivatedRoute);
  readonly translationService = inject(TranslationService);

  showPwaBanner = true;
  enCours = false;
  recuAffiche: Versement | null = null;
  numeroInvalide = false;
  afficherPopupConfirmationFrais = false;
  montantTotalAvecFrais = 0;
  private payloadEnAttente: CreerVersementDto | null = null;

  ngOnInit(): void {
    this.chargerRubriquesOptions();
    this.verifierReferenceEtAfficherRecu();
    this.route.queryParams.subscribe(() => {
      this.verifierReferenceEtAfficherRecu();
    });
  }

  private verifierReferenceEtAfficherRecu(): void {
    let refTrouvee: string | null = null;

    // 1. Extraction directe par motif CSR-AAAA-XXXXXX dans l'URL
    if (typeof window !== 'undefined' && window.location?.href) {
      const urlMatch = window.location.href.match(/CSR-\d{4}-\d+/i);
      if (urlMatch) {
        refTrouvee = urlMatch[0];
      }
    }

    // 2. Extraction via les queryParams
    if (!refTrouvee) {
      const qp = this.route.snapshot.queryParams;
      refTrouvee = qp['reference'] || qp['ref'] || qp['order_id'] || qp['versementRef'] || qp['simulated_ref'] || qp['id'] || null;
      if (refTrouvee) {
        refTrouvee = refTrouvee.split('?')[0].split('&')[0].trim();
      }
    }

    // 3. Fallback localStorage si GeniusPay redirige sans paramètres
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
      // Vérifie d'abord auprès de GeniusPay via le backend pour mettre à jour le statut immédiatement
      this.versementService.verifierPaiement(refTrouvee).subscribe({
        next: (v) => {
          if (v) this.recuAffiche = v;
        },
        error: () => {
          this.versementService.obtenirParReference(refTrouvee!).subscribe({
            next: (v) => {
              if (v) this.recuAffiche = v;
            }
          });
        }
      });
    }
  }

  fermerRecu(): void {
    this.recuAffiche = null;
    try {
      localStorage.removeItem('salve_dernier_versement_ref');
      localStorage.removeItem('salve_dernier_versement_time');
    } catch {}
  }

  ouvrirQrModal(): void {
    this.qrModalService.open();
  }

  rubriquesOptions: RubriqueOption[] = [];
  motifSelectionne: MotifVersement = 'COTISATION';
  pupitreSelectionne: Pupitre = 'SOPRANO';
  nomDonateur = '';
  telephone = '';
  montant = 5000;
  montantPersonnalise = false;
  montantLibre = 15000;
  operateurSelectionne: OperateurPaiement = 'WAVE';

  // Champs de personnalisation pour motifs dynamiques
  motifAutrePrecision = '';
  readonly sousOptionsSociale = [
    { libelle: 'Naissance', icon: 'child_care' },
    { libelle: 'Mariage', icon: 'favorite' },
    { libelle: 'Décès', icon: 'church' },
    { libelle: 'Autre', icon: 'more_horiz' }
  ];
  sousOptionsSocialeDynamiques: { libelle: string; icon: string }[] = [
    { libelle: 'Naissance', icon: 'child_care' },
    { libelle: 'Mariage', icon: 'favorite' },
    { libelle: 'Décès', icon: 'church' }
  ];
  sousOptionSociale = 'Naissance';
  commentaireSocial = '';

  readonly sousOptionsEvenement = ['Fête de fin d\'année', 'Anniversaire', 'Autre événement'];
  sousOptionsEvenementDynamiques: string[] = ['Fête de fin d\'année', 'Anniversaire', 'Autre événement'];
  sousOptionEvenement = 'Fête de fin d\'année';
  evenementAutrePrecision = '';

  sousOptionsCaritativeDynamiques: string[] = ['Don orphelinat', 'Visite aux malades', 'Autre'];
  sousOptionCaritative = 'Don orphelinat';
  motifCaritatifPrecision = '';

  dropdownRubriqueOuvert = false;

  readonly motifs: { valeur: MotifVersement; libelle: string; icon: string; description: string }[] = [
    { valeur: 'COTISATION', libelle: 'Cotisation', icon: 'payments', description: 'Cotisation mensuelle des choristes' },
    { valeur: 'FONDS_SOUTIEN', libelle: 'Fonds de soutien', icon: 'account_balance', description: 'Soutien aux activités et grands projets' },
    { valeur: 'ACTION_SOCIALE', libelle: 'Action sociale', icon: 'diversity_1', description: 'Naissance, Mariage, Décès' },
    { valeur: 'ACTION_CARITATIVE', libelle: 'Action caritative', icon: 'volunteer_activism', description: 'Dons orphelinats, aide aux malades' },
    { valeur: 'EVENEMENT', libelle: 'Événement', icon: 'celebration', description: 'Fête de fin d\'année, Anniversaire' },
    { valeur: 'DON_LIBRE', libelle: 'Don Libre', icon: 'redeem', description: 'Don libre et généreux' },
    { valeur: 'CONCERT', libelle: 'Concert', icon: 'music_note', description: 'Billetterie et soutien concert' },
    { valeur: 'UNIFORME', libelle: 'Uniforme & Tenue', icon: 'checkroom', description: 'Tenues et accessoires de choeur' },
    { valeur: 'PROJET', libelle: 'Projet Spécial', icon: 'campaign', description: 'Projets d\'envergure' },
    { valeur: 'AUTRE', libelle: 'Autre motif', icon: 'more_horiz', description: 'Autre contribution spécifique' }
  ];

  obtenirLibelleMotif(valeur: MotifVersement): string {
    return this.translationService.tMotif(valeur, this.motifs.find(m => m.valeur === valeur)?.libelle || valeur);
  }

  obtenirIconeMotif(valeur: MotifVersement): string {
    return this.motifs.find(m => m.valeur === valeur)?.icon || 'payments';
  }

  obtenirDescriptionMotif(valeur: MotifVersement): string {
    const key = `MOTIFS.${valeur}_DESC`;
    const translated = this.translationService.t(key);
    return translated !== key ? translated : (this.motifs.find(m => m.valeur === valeur)?.description || '');
  }

  selectionnerMotifDepuisMenu(valeur: MotifVersement): void {
    this.selectionnerMotif(valeur);
    this.dropdownRubriqueOuvert = false;
  }

  dropdownPupitreOuvert = false;

  readonly pupitres: { valeur: Pupitre; libelle: string; icon: string; description: string }[] = [
    { valeur: 'SOPRANO', libelle: 'Soprano', icon: 'queue_music', description: 'Voix aiguë femmes' },
    { valeur: 'ALTO', libelle: 'Alto', icon: 'library_music', description: 'Voix grave femmes' },
    { valeur: 'TENOR', libelle: 'Ténor', icon: 'music_note', description: 'Voix aiguë hommes' },
    { valeur: 'BASSE', libelle: 'Basse', icon: 'graphic_eq', description: 'Voix grave hommes' },
    { valeur: 'MAESTRO', libelle: 'Maestro', icon: 'person_play', description: 'Direction musicale & Chefs de chœur' },
    { valeur: 'BIENFAITEUR', libelle: 'Bienfaiteur', icon: 'favorite', description: 'Ami & Bienfaiteur de la chorale' }
  ];

  obtenirLibellePupitre(valeur: Pupitre): string {
    return this.translationService.tPupitre(valeur, this.pupitres.find(p => p.valeur === valeur)?.libelle || valeur);
  }

  obtenirIconePupitre(valeur: Pupitre): string {
    return this.pupitres.find(p => p.valeur === valeur)?.icon || 'queue_music';
  }

  obtenirDescriptionPupitre(valeur: Pupitre): string {
    const key = `PUPITRES.${valeur}_DESC`;
    const translated = this.translationService.t(key);
    return translated !== key ? translated : (this.pupitres.find(p => p.valeur === valeur)?.description || '');
  }

  selectionnerPupitreDepuisMenu(valeur: Pupitre): void {
    this.selectionnerPupitre(valeur);
    this.dropdownPupitreOuvert = false;
  }

  readonly montantsPredifinis = [2500, 5000, 10000];

  selectionnerMotif(motif: MotifVersement): void {
    this.motifSelectionne = motif;
  }

  selectionnerPupitre(pupitre: Pupitre): void {
    this.pupitreSelectionne = pupitre;
  }

  selectionnerMontant(valeur: number): void {
    this.montantPersonnalise = false;
    this.montant = valeur;
  }

  activerMontantPersonnalise(): void {
    this.montantPersonnalise = true;
    this.montant = this.montantLibre || 1000;
  }

  onMontantLibreChange(val: number): void {
    this.montant = val || 0;
  }

  selectionnerOperateur(op: OperateurPaiement): void {
    this.operateurSelectionne = op;
  }

  afficherMontant(): string {
    const val = this.montantPersonnalise ? this.montantLibre : this.montant;
    return (val || 0).toLocaleString('fr-FR') + ' F';
  }

  installerPwa(): void {
    this.pwaService.installApp();
    this.showPwaBanner = false;
  }

  onImageError(e: any): void {
    // Fallback if image path differs
    e.target.src = 'https://lh3.googleusercontent.com/aida-public/AB6AXuBllCo0wndYRCvqm71yn95p4fqMQgCsNc9pLRRjxabuN14rWvPfJ-VwBJYLWd6moRMjTstMJ-vkRsLF-v8J8agLcTqQLHMIRsrrSA4mnjDrMWVcLQ3UEMB6fWB99rOFXi-AXJZsHgV2FQyOWe6QyvJWY2gwaF1VO4bx6WuSqvUcfJCCfrnug-qsOs0q2BNzSPvjaP5JJUMoiI84igWuWktpWHv_rtEjvXx7Pzl-ymEY_5lwfcZEY6wylSFtOeHZNPtoXQ';
  }

  validerOffrande(): void {
    const nom = this.nomDonateur.trim() || 'Bienfaiteur Anonyme';
    const tel = (this.telephone || '').trim().replace(/\s+/g, '');

    if (!tel || tel.length < 8) {
      this.numeroInvalide = true;
      alert('Le numéro de téléphone Mobile Money est obligatoire pour effectuer le versement.');
      return;
    }
    this.numeroInvalide = false;

    const montantFinal = this.montantPersonnalise ? (this.montantLibre || 1000) : this.montant;

    if (montantFinal < 200) {
      alert('Le montant minimum pour un versement Mobile Money (Wave, Orange, MTN) est de 200 FCFA.');
      return;
    }

    let libelleCampagne = this.motifs.find(m => m.valeur === this.motifSelectionne)?.libelle || this.motifSelectionne;
    let detailCommentaire = `Versement ${libelleCampagne} pour la Chorale Salve Regina`;

    if (this.motifSelectionne === 'AUTRE') {
      const precision = this.motifAutrePrecision.trim();
      if (precision) {
        libelleCampagne = precision;
        detailCommentaire = `Autre motif: ${precision}`;
      }
    } else if (this.motifSelectionne === 'ACTION_SOCIALE') {
      const sousOpt = this.sousOptionSociale || 'Générale';
      const commUser = (this.commentaireSocial || '').trim();
      const commConfig = (this.commentaireSocialConfigure || '').trim();
      libelleCampagne = sousOpt;
      if (commConfig && commUser) {
        detailCommentaire = `${commConfig} - Note: ${commUser}`;
      } else if (commUser) {
        detailCommentaire = commUser;
      } else if (commConfig) {
        detailCommentaire = commConfig;
      } else {
        detailCommentaire = `Action sociale - ${sousOpt}`;
      }
      if (detailCommentaire.length > 255) {
        detailCommentaire = detailCommentaire.substring(0, 255);
      }
    } else if (this.motifSelectionne === 'EVENEMENT') {
      const evNom = this.sousOptionEvenement === 'Autre événement'
        ? (this.evenementAutrePrecision.trim() || 'Événement spécial')
        : this.sousOptionEvenement;
      const commConfig = (this.commentaireEvenementConfigure || '').trim();
      libelleCampagne = evNom;
      detailCommentaire = commConfig ? `${evNom} (${commConfig})` : `Événement: ${evNom}`;
    } else if (this.motifSelectionne === 'ACTION_CARITATIVE') {
      const prec = this.sousOptionCaritative === 'Autre'
        ? (this.motifCaritatifPrecision.trim() || 'Action caritative')
        : (this.sousOptionCaritative || 'Action caritative');
      const commConfig = (this.commentaireCaritatifConfigure || '').trim();
      libelleCampagne = prec;
      detailCommentaire = commConfig ? `${prec} (${commConfig})` : `Action caritative: ${prec}`;
    } else if (this.motifSelectionne === 'FONDS_SOUTIEN') {
      libelleCampagne = 'Fonds de soutien';
      detailCommentaire = 'Contribution au Fonds de soutien';
    }

    this.montantTotalAvecFrais = Math.round(montantFinal * 1.01);

    this.payloadEnAttente = {
      nomDonateur: nom,
      telephone: tel,
      pupitre: this.pupitreSelectionne,
      motif: this.motifSelectionne,
      campagne: libelleCampagne,
      montant: this.montantTotalAvecFrais,
      operateur: this.operateurSelectionne,
      commentaire: detailCommentaire
    };

    this.afficherPopupConfirmationFrais = true;
  }

  annulerConfirmationFrais(): void {
    this.afficherPopupConfirmationFrais = false;
    this.payloadEnAttente = null;
  }

  confirmerEtPayer(): void {
    if (!this.payloadEnAttente) return;
    const payload = this.payloadEnAttente;
    this.afficherPopupConfirmationFrais = false;
    this.payloadEnAttente = null;

    this.enCours = true;
    this.versementService.creerVersement(payload).subscribe({
      next: (res: Versement) => {
        this.enCours = false;
        this.recuAffiche = res;

        try {
          localStorage.setItem('salve_dernier_versement_ref', res.reference);
          localStorage.setItem('salve_dernier_versement_time', Date.now().toString());
        } catch {}

        // Redirection directe vers la page de paiement sécurisée (Wave ou GeniusPay)
        if (res.urlPaiement && res.urlPaiement.startsWith('http')) {
          console.log('Session de paiement réelle GeniusPay initialisée:', res.urlPaiement);
          window.location.href = res.urlPaiement;
        }
      },
      error: (err: any) => {
        this.enCours = false;
        const msg = err?.error?.detail || err?.error?.message || "Impossible d'initier le paiement. Veuillez vérifier le montant (minimum 200 FCFA) et votre numéro.";
        alert(msg);
      }
    });
  }

  chargerRubriquesOptions(): void {
    this.versementService.listerRubriquesOptions().subscribe({
      next: (options) => {
        this.rubriquesOptions = options || [];

        // 1. Actions Sociales
        const soc = (options || []).filter(o => o.typeRubrique === 'ACTION_SOCIALE' && o.actif !== false);
        if (soc.length > 0) {
          this.sousOptionsSocialeDynamiques = soc.map(s => ({
            libelle: s.titre,
            icon: s.titre.toLowerCase().includes('naissance') ? 'child_care' :
                  s.titre.toLowerCase().includes('mariage') ? 'favorite' :
                  s.titre.toLowerCase().includes('décès') || s.titre.toLowerCase().includes('deces') ? 'church' : 'diversity_1'
          }));
          if (!this.sousOptionsSocialeDynamiques.some(s => s.libelle === 'Autre')) {
            this.sousOptionsSocialeDynamiques.push({ libelle: 'Autre', icon: 'more_horiz' });
          }
        }
        if (this.sousOptionsSocialeDynamiques.length > 0 && !this.sousOptionSociale) {
          this.sousOptionSociale = this.sousOptionsSocialeDynamiques[0].libelle;
        }

        // 2. Actions Caritatives
        const carit = options.filter(o => o.typeRubrique === 'ACTION_CARITATIVE' && o.actif !== false);
        if (carit.length > 0) {
          this.sousOptionsCaritativeDynamiques = carit.map(c => c.titre);
          if (!this.sousOptionsCaritativeDynamiques.includes('Autre')) {
            this.sousOptionsCaritativeDynamiques.push('Autre');
          }
        }
        if (this.sousOptionsCaritativeDynamiques.length > 0) {
          this.sousOptionCaritative = this.sousOptionsCaritativeDynamiques[0];
        }

        // 3. Événements (par défaut : Fête de fin d'année et Anniversaire)
        const evs = options.filter(o => o.typeRubrique === 'EVENEMENT' && o.actif !== false);
        if (evs.length > 0) {
          this.sousOptionsEvenementDynamiques = evs.map(e => e.titre);
          if (!this.sousOptionsEvenementDynamiques.includes('Autre événement')) {
            this.sousOptionsEvenementDynamiques.push('Autre événement');
          }
        }
        if (this.sousOptionsEvenementDynamiques.length > 0 && !this.sousOptionEvenement) {
          this.sousOptionEvenement = this.sousOptionsEvenementDynamiques[0];
        }
      },
      error: () => {}
    });
  }

  get commentaireSocialConfigure(): string {
    if (!this.sousOptionSociale) return '';
    const opt = this.rubriquesOptions.find(o =>
      o.typeRubrique === 'ACTION_SOCIALE' &&
      o.titre?.trim().toLowerCase() === this.sousOptionSociale.trim().toLowerCase()
    );
    return opt?.description || '';
  }

  get commentaireCaritatifConfigure(): string {
    if (!this.sousOptionCaritative) return '';
    const opt = this.rubriquesOptions.find(o =>
      o.typeRubrique === 'ACTION_CARITATIVE' &&
      o.titre?.trim().toLowerCase() === this.sousOptionCaritative.trim().toLowerCase()
    );
    return opt?.description || '';
  }

  get commentaireEvenementConfigure(): string {
    if (!this.sousOptionEvenement) return '';
    const opt = this.rubriquesOptions.find(o =>
      o.typeRubrique === 'EVENEMENT' &&
      o.titre?.trim().toLowerCase() === this.sousOptionEvenement.trim().toLowerCase()
    );
    return opt?.description || '';
  }

  selectionnerSousOptionSociale(libelle: string): void {
    this.sousOptionSociale = libelle;
  }

  selectionnerSousOptionEvenement(libelle: string): void {
    this.sousOptionEvenement = libelle;
  }

  selectionnerSousOptionCaritative(libelle: string): void {
    this.sousOptionCaritative = libelle;
  }
}
