import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { VersementService } from '../../core/services/versement.service';
import {
  BilanTresorerie,
  CompteTresorier,
  CreerCompteDto,
  CreerDecaissementDto,
  Decaissement,
  TypeCompteFonds,
  Versement
} from '../../core/models/versement.model';
import { ReceiptModalComponent } from '../../shared/components/receipt-modal/receipt-modal.component';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-tresorerie',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ReceiptModalComponent, TranslatePipe],
  templateUrl: './tresorerie.component.html'
})
export class TresorerieComponent implements OnInit {
  private readonly versementService = inject(VersementService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly translationService = inject(TranslationService);

  // Navigation dans la page
  pageActive: 'SOLDES' | 'HISTORIQUE' | 'COMPTES' = 'SOLDES';

  // Données
  bilan: BilanTresorerie | null = null;
  decaissements: Decaissement[] = [];
  versements: Versement[] = [];
  versementsFiltres: Versement[] = [];
  chargementDonnees = false;

  // Filtres Historique (Search bar + Dropdowns stylisés)
  rechercheTexte = '';
  motifFiltre = 'TOUS';
  pupitreFiltre = 'TOUS';
  dropdownRubriqueFiltreOuvert = false;
  dropdownPupitreFiltreOuvert = false;

  // Filtre liste décaissements
  filtreTypeDecaissement: 'TOUS' | 'GENERAL' | 'FONDS_SOUTIEN' = 'TOUS';

  // Modal décaissement
  afficherModalDecaissement = false;
  dropdownDecaissementRubriqueOuvert = false;
  nouveauDecaissementType: TypeCompteFonds = 'GENERAL';
  nouveauDecaissementRubrique = 'COTISATION';
  nouveauDecaissementMontant: number | null = null;
  nouveauDecaissementMotif = '';
  nouveauDecaissementBeneficiaire = '';
  nouveauDecaissementAuteur = '';
  chargementDecaissement = false;
  erreurDecaissement = '';

  // Modal confirmation suppression décaissement
  decaissementASupprimer: Decaissement | null = null;
  chargementSuppression = false;

  readonly dateActuelle = new Date();
  recuSelectionne: Versement | null = null;

  // Export Excel (spinners indépendants)
  enExportExcelGlobal = false;
  enExportExcelFonds = false;

  // Gestion des Comptes Trésorières (Admin)
  comptesAdmin: CompteTresorier[] = [];
  chargementComptes = false;
  afficherModalAjoutCompte = false;
  nouveauCompteNom = '';
  nouveauCompteIdentifiant = '';
  nouveauCompteTelephone = '';
  nouveauCompteMotDePasse = '';
  erreurAjoutCompte = '';
  chargementAjoutCompte = false;

  afficherModalReinitMdp = false;
  compteSelectionneReinit: CompteTresorier | null = null;
  nouveauMdpReinit = '';
  erreurReinitMdp = '';
  chargementReinitMdp = false;

  readonly pupitres = ['Soprano', 'Alto', 'Ténor', 'Basse', 'Maestro', 'Ami / Bienfaiteur'];

  readonly motifsPredefinis = [
    { code: 'COTISATION', libelle: 'Cotisation' },
    { code: 'FONDS_SOUTIEN', libelle: 'Fonds de soutien' },
    { code: 'ACTION_SOCIALE', libelle: 'Action sociale' },
    { code: 'ACTION_CARITATIVE', libelle: 'Action caritative' },
    { code: 'EVENEMENT', libelle: 'Événement' },
    { code: 'DON_LIBRE', libelle: 'Don Libre' },
    { code: 'CONCERT', libelle: 'Concert' },
    { code: 'UNIFORME', libelle: 'Uniforme & Tenue' },
    { code: 'PROJET', libelle: 'Projet Spécial' },
    { code: 'AUTRE', libelle: 'Autre' }
  ];

  get nomConnecte(): string {
    return this.versementService.obtenirNomConnecte();
  }

  get roleConnecte(): string {
    return this.versementService.obtenirRoleConnecte();
  }

  get estAdmin(): boolean {
    return this.versementService.estAdmin();
  }

  get motifsDisponibles(): { code: string; libelle: string }[] {
    const map = new Map<string, string>();
    this.motifsPredefinis.forEach(m => map.set(m.code, m.libelle));
    this.versements.forEach(v => {
      if (v.motif && !map.has(v.motif)) {
        map.set(v.motif, v.motifLibelle || v.motif);
      }
    });
    return Array.from(map.entries()).map(([code, libelle]) => ({ code, libelle }));
  }

  get versementsFondsSoutien(): Versement[] {
    return this.versements.filter(v => v.motif === 'FONDS_SOUTIEN' || (v.campagne && v.campagne.includes('Fonds de soutien')));
  }

  get decaissementsFondsSoutien(): Decaissement[] {
    return this.decaissements.filter(d => d.typeFonds === 'FONDS_SOUTIEN');
  }

  get decaissementsFiltres(): Decaissement[] {
    if (this.filtreTypeDecaissement === 'TOUS') {
      return this.decaissements;
    }
    return this.decaissements.filter(d => d.typeFonds === this.filtreTypeDecaissement);
  }

  get totalVersementsFiltres(): number {
    return this.versementsFiltres.reduce((sum, v) => sum + (v.montant || 0), 0);
  }

  ngOnInit(): void {
    if (!this.versementService.estConnecte()) {
      this.router.navigate(['/connexion'], { queryParams: { returnUrl: '/tresorerie' } });
      return;
    }

    // Valider la session côté backend pour garantir que le rôle et le jeton sont à jour
    this.versementService.verifierSession().subscribe({
      next: (res) => {
        if (res && res.actif === false && res.connecte === false) {
          this.router.navigate(['/connexion'], { queryParams: { returnUrl: '/tresorerie' } });
          return;
        }
        if (this.pageActive === 'COMPTES' && !this.estAdmin) {
          this.changerPage('SOLDES');
        }
      },
      error: (err) => {
        if (err?.status === 401) {
          this.router.navigate(['/connexion'], { queryParams: { returnUrl: '/tresorerie' } });
        }
      }
    });

    this.chargerDonnees();

    // Sous-page demandée via l'URL
    this.route.url.subscribe(segments => {
      const path = segments.map(s => s.path).join('/');
      if (path.includes('historique')) {
        this.pageActive = 'HISTORIQUE';
      } else if (path.includes('comptes')) {
        if (this.estAdmin) {
          this.changerPage('COMPTES');
        } else {
          this.changerPage('SOLDES');
        }
      } else {
        this.pageActive = 'SOLDES';
      }
    });
  }

  changerPage(page: 'SOLDES' | 'HISTORIQUE' | 'COMPTES'): void {
    if (page === 'COMPTES' && !this.estAdmin) {
      this.pageActive = 'SOLDES';
      return;
    }
    this.pageActive = page;
    if (page === 'COMPTES' && this.estAdmin) {
      this.chargerComptesAdmin();
    }
  }

  deconnecter(): void {
    this.versementService.deconnecter();
    this.router.navigate(['/connexion']);
  }

  chargerDonnees(): void {
    this.chargementDonnees = true;

    // 1. Charger les soldes
    this.versementService.obtenirBilan().subscribe({
      next: (b) => this.bilan = b,
      error: (e) => console.warn('Bilan indisponible:', e)
    });

    // 2. Charger les décaissements
    this.versementService.listerDecaissements().subscribe({
      next: (d) => this.decaissements = d || [],
      error: (e) => console.warn('Décaissements indisponibles:', e)
    });

    // 3. Charger les versements validés
    this.versementService.listerVersements(undefined, undefined, 'VALIDE').subscribe({
      next: (data) => {
        this.versements = (data || []).filter(v => v.statut === 'VALIDE');
        this.appliquerFiltre();
        this.chargementDonnees = false;
      },
      error: () => {
        this.versements = [];
        this.appliquerFiltre();
        this.chargementDonnees = false;
      }
    });
  }

  appliquerFiltre(): void {
    const q = (this.rechercheTexte || '').trim().toLowerCase();

    this.versementsFiltres = this.versements.filter(v => {
      const matchPupitre = this.pupitreFiltre === 'TOUS' ||
        (v.pupitreLibelle && v.pupitreLibelle.toLowerCase().includes(this.pupitreFiltre.toLowerCase())) ||
        (v.pupitre && v.pupitre.toLowerCase().includes(this.pupitreFiltre.toLowerCase()));

      const matchMotif = this.motifFiltre === 'TOUS' ||
        v.rubrique === this.motifFiltre ||
        v.motif === this.motifFiltre ||
        (v.rubriqueLibelle && v.rubriqueLibelle.toLowerCase().includes(this.motifFiltre.toLowerCase())) ||
        (v.motifLibelle && v.motifLibelle.toLowerCase().includes(this.motifFiltre.toLowerCase()));

      const matchRecherche = !q ||
        (v.nomDonateur && v.nomDonateur.toLowerCase().includes(q)) ||
        (v.telephone && v.telephone.includes(q)) ||
        (v.reference && v.reference.toLowerCase().includes(q)) ||
        (v.campagne && v.campagne.toLowerCase().includes(q)) ||
        (v.commentaire && v.commentaire.toLowerCase().includes(q));

      return matchPupitre && matchMotif && matchRecherche;
    });
  }

  // =========================================================================
  // GESTION DES DÉCAISSEMENTS
  // =========================================================================

  ouvrirModalDecaissement(typeFonds: TypeCompteFonds = 'GENERAL'): void {
    this.nouveauDecaissementType = typeFonds;
    this.nouveauDecaissementRubrique = typeFonds === 'FONDS_SOUTIEN' ? 'FONDS_SOUTIEN' : 'COTISATION';
    this.dropdownDecaissementRubriqueOuvert = false;
    this.nouveauDecaissementMontant = null;
    this.nouveauDecaissementMotif = '';
    this.nouveauDecaissementBeneficiaire = '';
    this.nouveauDecaissementAuteur = this.nomConnecte || 'Trésorière';
    this.erreurDecaissement = '';
    this.afficherModalDecaissement = true;
  }

  get soldeDisponiblePourDecaissement(): number {
    if (!this.bilan) return 0;
    return this.nouveauDecaissementType === 'FONDS_SOUTIEN'
      ? (this.bilan.soldeFondsSoutien || 0)
      : (this.bilan.soldeGeneral || 0);
  }

  get retraitDepasseSolde(): boolean {
    const mnt = this.nouveauDecaissementMontant || 0;
    return mnt > 0 && (mnt * 1.01) > this.soldeDisponiblePourDecaissement;
  }

  selectionnerRubriqueDecaissement(code: string): void {
    this.nouveauDecaissementRubrique = code;
    this.dropdownDecaissementRubriqueOuvert = false;
  }

  obtenirDescriptionMotif(code: string): string {
    const key = `MOTIFS.${code}_DESC`;
    const translated = this.translationService.t(key);
    return translated !== key ? translated : '';
  }

  validerNouveauDecaissement(): void {
    const mnt = this.nouveauDecaissementMontant;
    const motif = (this.nouveauDecaissementMotif || '').trim();

    if (!mnt || mnt <= 0) {
      this.erreurDecaissement = this.translationService.t('TREASURY.ERR_INVALID_AMOUNT');
      return;
    }
    if (this.retraitDepasseSolde) {
      this.erreurDecaissement = this.translationService.t('TREASURY.ERR_INSUFFICIENT_BALANCE', {
        available: this.soldeDisponiblePourDecaissement.toLocaleString(),
        required: (mnt * 1.01).toLocaleString()
      });
      return;
    }
    if (!motif) {
      this.erreurDecaissement = this.translationService.t('TREASURY.ERR_MOTIF_REQUIRED');
      return;
    }

    const dto: CreerDecaissementDto = {
      typeFonds: this.nouveauDecaissementType,
      montant: mnt,
      motif: motif,
      rubrique: this.nouveauDecaissementRubrique,
      beneficiaire: this.nouveauDecaissementBeneficiaire.trim() || undefined,
      auteur: this.nouveauDecaissementAuteur.trim() || this.nomConnecte
    };

    this.chargementDecaissement = true;
    this.erreurDecaissement = '';

    this.versementService.creerDecaissement(dto).subscribe({
      next: () => {
        this.chargementDecaissement = false;
        this.afficherModalDecaissement = false;
        this.chargerDonnees();
      },
      error: (err) => {
        this.chargementDecaissement = false;
        this.erreurDecaissement = err?.error?.message || 'Erreur lors de l\'enregistrement du décaissement.';
      }
    });
  }

  demanderSuppressionDecaissement(d: Decaissement): void {
    this.decaissementASupprimer = d;
  }

  annulerSuppressionDecaissement(): void {
    if (this.chargementSuppression) return;
    this.decaissementASupprimer = null;
  }

  confirmerSuppressionDecaissement(): void {
    const id = this.decaissementASupprimer?.id;
    if (!id) return;
    this.chargementSuppression = true;
    this.versementService.supprimerDecaissement(id).subscribe({
      next: () => {
        this.chargementSuppression = false;
        this.decaissementASupprimer = null;
        this.chargerDonnees();
      },
      error: (e) => {
        this.chargementSuppression = false;
        alert('Erreur lors de la suppression: ' + (e?.error?.message || e.message));
      }
    });
  }

  // =========================================================================
  // EXPORTATION EXCEL (.XLSX)
  // =========================================================================

  exporterExcelGlobal(): void {
    this.enExportExcelGlobal = true;
    this.versementService.telechargerExportGlobal().subscribe({
      next: (blob) => {
        this.enExportExcelGlobal = false;
        this.declencherTelechargement(blob, 'Rapport_Tresorerie_SalveRegina.xlsx');
      },
      error: (err) => {
        this.enExportExcelGlobal = false;
        alert('Erreur lors de l\'export Excel : ' + (err?.error?.message || 'Vérifiez votre connexion.'));
      }
    });
  }

  exporterExcelFonds(): void {
    this.enExportExcelFonds = true;
    this.versementService.telechargerExportFonds().subscribe({
      next: (blob) => {
        this.enExportExcelFonds = false;
        this.declencherTelechargement(blob, 'Rapport_Fonds_Soutien_SalveRegina.xlsx');
      },
      error: (err) => {
        this.enExportExcelFonds = false;
        alert('Erreur lors de l\'export Excel du Fonds de Soutien : ' + (err?.error?.message || 'Vérifiez votre connexion.'));
      }
    });
  }

  private declencherTelechargement(blob: Blob, nomFichier: string): void {
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = nomFichier;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
  }

  // =========================================================================
  // GESTION DES COMPTES TRÉSORIÈRES (RÉSERVÉ À L'ADMINISTRATEUR)
  // =========================================================================

  chargerComptesAdmin(): void {
    this.chargementComptes = true;
    this.versementService.listerComptesAdmin().subscribe({
      next: (comptes) => {
        this.comptesAdmin = comptes;
        this.chargementComptes = false;
      },
      error: (err) => {
        console.error('Erreur chargement comptes:', err);
        this.chargementComptes = false;
      }
    });
  }

  ouvrirModalAjoutCompte(): void {
    this.nouveauCompteNom = '';
    this.nouveauCompteIdentifiant = '';
    this.nouveauCompteTelephone = '';
    this.nouveauCompteMotDePasse = '';
    this.erreurAjoutCompte = '';
    this.afficherModalAjoutCompte = true;
  }

  creerCompteAdmin(): void {
    if (!this.nouveauCompteNom.trim() || !this.nouveauCompteIdentifiant.trim() || !this.nouveauCompteMotDePasse.trim()) {
      this.erreurAjoutCompte = 'Tous les champs obligatoires doivent être renseignés.';
      return;
    }

    const dto: CreerCompteDto = {
      nom: this.nouveauCompteNom.trim(),
      identifiant: this.nouveauCompteIdentifiant.trim(),
      telephone: this.nouveauCompteTelephone.trim() || undefined,
      motDePasse: this.nouveauCompteMotDePasse.trim(),
      role: 'ROLE_TRESORERIE'
    };

    this.chargementAjoutCompte = true;
    this.erreurAjoutCompte = '';

    this.versementService.creerCompteAdmin(dto).subscribe({
      next: () => {
        this.chargementAjoutCompte = false;
        this.afficherModalAjoutCompte = false;
        this.chargerComptesAdmin();
      },
      error: (err) => {
        this.chargementAjoutCompte = false;
        this.erreurAjoutCompte = err?.error?.erreur || err?.error?.message || 'Erreur lors de la création du compte.';
      }
    });
  }

  toggleStatutCompte(compte: CompteTresorier): void {
    this.versementService.toggleStatutCompteAdmin(compte.id).subscribe({
      next: (misAJour) => {
        compte.actif = misAJour.actif;
      },
      error: (err) => {
        alert('Erreur: ' + (err?.error?.erreur || err?.error?.message || 'Impossible de modifier le statut'));
      }
    });
  }

  ouvrirModalReinitialiserMdp(compte: CompteTresorier): void {
    this.compteSelectionneReinit = compte;
    this.nouveauMdpReinit = '';
    this.erreurReinitMdp = '';
    this.afficherModalReinitMdp = true;
  }

  validerReinitialiserMdp(): void {
    if (!this.compteSelectionneReinit || !this.nouveauMdpReinit.trim()) {
      this.erreurReinitMdp = 'Veuillez saisir le nouveau mot de passe.';
      return;
    }

    this.chargementReinitMdp = true;
    this.erreurReinitMdp = '';

    this.versementService.reinitialiserMdpAdmin(this.compteSelectionneReinit.id, this.nouveauMdpReinit.trim()).subscribe({
      next: () => {
        this.chargementReinitMdp = false;
        this.afficherModalReinitMdp = false;
        alert(`Mot de passe réinitialisé avec succès pour ${this.compteSelectionneReinit?.nom}.`);
      },
      error: (err) => {
        this.chargementReinitMdp = false;
        this.erreurReinitMdp = err?.error?.erreur || err?.error?.message || 'Erreur lors de la réinitialisation.';
      }
    });
  }

  supprimerCompte(compte: CompteTresorier): void {
    if (!confirm(`Confirmez-vous la suppression du compte de « ${compte.nom} » ?`)) {
      return;
    }

    this.versementService.supprimerCompteAdmin(compte.id).subscribe({
      next: () => {
        this.comptesAdmin = this.comptesAdmin.filter(c => c.id !== compte.id);
      },
      error: (err) => {
        alert('Erreur: ' + (err?.error?.erreur || err?.error?.message || 'Impossible de supprimer ce compte'));
      }
    });
  }

  // =========================================================================
  // DROPDOWNS STYLISÉS DES FILTRES
  // =========================================================================

  getLibelleMotifFiltre(): string {
    if (this.motifFiltre === 'TOUS') return 'Toutes les rubriques';
    const found = this.motifsDisponibles.find(m => m.code === this.motifFiltre);
    return found ? found.libelle : this.motifFiltre;
  }

  getIconeMotif(code: string): string {
    switch (code) {
      case 'COTISATION': return 'payments';
      case 'FONDS_SOUTIEN': return 'account_balance';
      case 'ACTION_SOCIALE': return 'diversity_1';
      case 'ACTION_CARITATIVE': return 'volunteer_activism';
      case 'EVENEMENT': return 'celebration';
      case 'DON_LIBRE': return 'redeem';
      case 'CONCERT': return 'music_note';
      case 'UNIFORME': return 'checkroom';
      case 'PROJET': return 'campaign';
      case 'TOUS': return 'category';
      default: return 'more_horiz';
    }
  }

  getLibellePupitreFiltre(): string {
    if (this.pupitreFiltre === 'TOUS') return 'Tous les pupitres';
    return this.pupitreFiltre;
  }

  getIconePupitre(pupitre: string): string {
    switch (pupitre.toLowerCase()) {
      case 'soprano': return 'queue_music';
      case 'alto': return 'library_music';
      case 'ténor':
      case 'tenor': return 'music_note';
      case 'basse': return 'graphic_eq';
      case 'maestro': return 'person_play';
      case 'ami / bienfaiteur':
      case 'bienfaiteur': return 'favorite';
      case 'tous': return 'groups';
      default: return 'music_note';
    }
  }

  selectionnerMotifFiltre(code: string): void {
    this.motifFiltre = code;
    this.dropdownRubriqueFiltreOuvert = false;
    this.appliquerFiltre();
  }

  selectionnerPupitreFiltre(pupitre: string): void {
    this.pupitreFiltre = pupitre;
    this.dropdownPupitreFiltreOuvert = false;
    this.appliquerFiltre();
  }
}
