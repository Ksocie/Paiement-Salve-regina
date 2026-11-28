package ci.salveregina.app;

import org.apache.poi.sl.usermodel.PaintStyle;
import org.apache.poi.xslf.usermodel.*;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;

public class GenerateurPowerPointGuide {

    // Couleurs de la charte graphique
    private static final Color COLOR_NAVY = new Color(30, 58, 138);       // #1E3A8A Bleu nuit
    private static final Color COLOR_GOLD = new Color(217, 119, 6);       // #D97706 Or noble
    private static final Color COLOR_DARK = new Color(31, 41, 55);        // #1F2937 Texte sombre
    private static final Color COLOR_MUTED = new Color(100, 116, 139);    // #64748B Gris neutre
    private static final Color COLOR_BG_LIGHT = new Color(248, 250, 252); // #F8FAFC Fond clair
    private static final Color COLOR_WHITE = Color.WHITE;
    private static final Color COLOR_CARD_BG = Color.WHITE;
    private static final Color COLOR_EMERALD = new Color(16, 185, 129);   // Vert validation

    @Test
    public void genererPresentationGuideUtilisateur() throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow()) {
            // Format écran large 16:9 (960 x 540 pt)
            ppt.setPageSize(new Dimension(960, 540));

            // -----------------------------------------------------------------
            // SLIDE 1 : COUVERTURE & ACCUEIL
            // -----------------------------------------------------------------
            XSLFSlide slide1 = ppt.createSlide();
            dessinerFond(slide1, COLOR_NAVY);

            // Devise
            XSLFTextBox boxDevise = slide1.createTextBox();
            boxDevise.setAnchor(new Rectangle(60, 50, 840, 30));
            creerParagraphe(boxDevise, "« QUI BENE CANTAT, BIS ORAT » • PAROISSE SAINT-JEAN ABIDJAN", COLOR_GOLD, 12, true, false);

            // Titre Principal
            XSLFTextBox boxTitre = slide1.createTextBox();
            boxTitre.setAnchor(new Rectangle(60, 110, 840, 120));
            creerParagraphe(boxTitre, "GUIDE UTILISATEUR & DE FORMATION", COLOR_WHITE, 34, true, false);
            creerParagraphe(boxTitre, "Plateforme Digitale de Gestion des Cotisations, Dons & Trésorerie PWA", COLOR_GOLD, 18, true, false);

            // Encadré Jubilé
            XSLFTextBox boxJubile = slide1.createTextBox();
            boxJubile.setAnchor(new Rectangle(60, 270, 840, 110));
            boxJubile.setFillColor(new Color(254, 243, 199)); // Ambre pastel
            creerParagraphe(boxJubile, "CÉLÉBRATION DU GRAND JUBILÉ — 20 ANS DE GRÂCE (2006 - 2026)", COLOR_GOLD, 14, true, false);
            creerParagraphe(boxJubile, "Une solution moderne, fluide et sécurisée intégrant Mobile Money (Wave, Orange, MTN, Moov),\nreçus officiels instantanés, traçabilité des décaissements et exports comptables Excel.", COLOR_DARK, 11, false, false);

            // Pied de page
            XSLFTextBox boxPied1 = slide1.createTextBox();
            boxPied1.setAnchor(new Rectangle(60, 440, 840, 50));
            creerParagraphe(boxPied1, "Destiné aux Donateurs, Choristes, Trésorières et Administrateurs • Version Officielle 2.0 (Novembre 2026)", new Color(203, 213, 225), 10, false, false);


            // -----------------------------------------------------------------
            // SLIDE 2 : LES PROFILS & RÔLES UTILISATEURS
            // -----------------------------------------------------------------
            XSLFSlide slide2 = ppt.createSlide();
            dessinerEnTete(slide2, "1. LES ACTEURS & LEURS DROITS D'ACCÈS", "Une séparation claire et sécurisée des responsabilités");

            dessinerCarte(slide2, 60, 120, 260, 340, "Fidèles & Donateurs", "Accès Public Libre",
                    "• Accès immédiat via QR Code ou lien\n" +
                    "• Dons libres ou dirigés par rubrique\n" +
                    "• Paiement Mobile Money instantané\n" +
                    "• Reçu officiel numérique téléchargeable\n" +
                    "• Aucun compte requis");

            dessinerCarte(slide2, 350, 120, 260, 340, "Choristes & Pupitres", "Membres Actifs",
                    "• Sélection du pupitre (Soprano, Alto, Ténor, Basse)\n" +
                    "• Règlement des cotisations statutaires\n" +
                    "• Contribution au Fonds de soutien social\n" +
                    "• Historique des reçus personnels\n" +
                    "• Suivi de la collecte du Jubilé 20 Ans");

            dessinerCarte(slide2, 640, 120, 260, 340, "Trésorerie & Admin", "Espace Protégé (Connexion)",
                    "• Accès par Identifiant et Mot de passe\n" +
                    "• Chiffrement BCrypt & Jeton JWT\n" +
                    "• Trésorière : Soldes, Décaissements, Excel\n" +
                    "• Admin : Création et gestion des comptes\n" +
                    "• Traçabilité 100% auditable");


            // -----------------------------------------------------------------
            // SLIDE 3 : COMMENT FAIRE UN VERSEMENT (DONATEURS & CHORISTES)
            // -----------------------------------------------------------------
            XSLFSlide slide3 = ppt.createSlide();
            dessinerEnTete(slide3, "2. COMMENT EFFECTUER UN VERSEMENT EN LIGNE", "Un parcours ultra-rapide en 3 étapes simples sans téléchargement d'application");

            dessinerCarte(slide3, 60, 120, 260, 340, "Étape 1 : Accès & Formulaire", "QR Code ou Lien",
                    "1. Scanner le QR Code présent sur les fiches ou à l'église (ou ouvrir l'URL)\n\n" +
                    "2. Saisir votre Nom & Prénoms\n\n" +
                    "3. Indiquer votre numéro de téléphone\n\n" +
                    "4. Choisir votre Pupitre ou 'Ami / Bienfaiteur'");

            dessinerCarte(slide3, 350, 120, 260, 340, "Étape 2 : Motif & Montant", "Clarté de l'affectation",
                    "1. Choisir la rubrique :\n" +
                    "   • Cotisation mensuelle\n" +
                    "   • Fonds de soutien fraternel\n" +
                    "   • Concert des 20 Ans de Grâce\n" +
                    "   • Don libre ou Action sociale\n\n" +
                    "2. Sélectionner un montant rapide ou saisir un montant libre (ex: 2 000 FCFA)");

            dessinerCarte(slide3, 640, 120, 260, 340, "Étape 3 : Paiement Mobile", "100% Sécurisé",
                    "1. Cliquer sur 'Valider le versement'\n\n" +
                    "2. Valider sur l'application Wave ou taper votre code secret Mobile Money (Orange, MTN, Moov)\n\n" +
                    "3. Dès validation, la page se met à jour automatiquement avec votre Reçu Officiel");


            // -----------------------------------------------------------------
            // SLIDE 4 : LE REÇU NUMÉRIQUE OFFICIEL
            // -----------------------------------------------------------------
            XSLFSlide slide4 = ppt.createSlide();
            dessinerEnTete(slide4, "3. LE REÇU NUMÉRIQUE OFFICIEL SCELLÉ", "Une preuve de paiement infalsifiable avec référence unique");

            dessinerCarte(slide4, 60, 120, 400, 340, "Caractéristiques du Reçu", "Transparence & Rigueur",
                    "• Numéro de Référence Unique horodaté (ex: SR-202611-0042)\n" +
                    "• Nom du donateur et pupitre rattaché\n" +
                    "• Libellé précis de la rubrique ou de l'événement\n" +
                    "• Montant exact réglé en Francs CFA\n" +
                    "• Badge vert 'VALIDÉ' certifié par le serveur\n" +
                    "• Devise officielle et sceau de la Paroisse");

            dessinerCarte(slide4, 500, 120, 400, 340, "Actions Disponibles", "Immédiat & Partageable",
                    "1. Partage direct WhatsApp :\n" +
                    "   Envoyez votre confirmation en un clic à la trésorière ou au chef de pupitre.\n\n" +
                    "2. Impression / Téléchargement PDF :\n" +
                    "   Conservez une copie numérique ou papier pour votre comptabilité personnelle.\n\n" +
                    "3. Contrôle instantané :\n" +
                    "   Le don est immédiatement crédité dans les totaux publics et les soldes du bureau.");


            // -----------------------------------------------------------------
            // SLIDE 5 : CONNEXION SÉCURISÉE (ESPACE BUREAU & TRÉSORERIE)
            // -----------------------------------------------------------------
            XSLFSlide slide5 = ppt.createSlide();
            dessinerEnTete(slide5, "4. CONNEXION SÉCURISÉE AU BACK-OFFICE", "Authentification protégée par Spring Security, BCrypt & JWT");

            dessinerCarte(slide5, 60, 120, 400, 340, "Procédure de Connexion", "Accès réservé",
                    "1. Rendez-vous sur la page /connexion (lien en bas de page d'accueil)\n\n" +
                    "2. Saisir votre Identifiant personnalisé (ex: 'admin' ou votre identifiant de trésorière)\n\n" +
                    "3. Saisir votre Mot de passe sécurisé\n\n" +
                    "4. Cliquer sur 'Se connecter'\n\n" +
                    "Un jeton chiffré JWT est généré, vous donnant accès à votre espace selon votre rôle.");

            dessinerCarte(slide5, 500, 120, 400, 340, "Sécurité & Confidentialité", "Normes d'entreprise",
                    "• Mots de passe hachés avec salage fort (BCrypt)\n" +
                    "• Session JWT sans cookie vulnérable\n" +
                    "• Déconnexion sécurisée disponible à tout moment via le bouton en haut à droite\n" +
                    "• Ségrégation étanche : seuls les comptes autorisés peuvent voir les soldes et opérer les décaissements.");


            // -----------------------------------------------------------------
            // SLIDE 6 : ESPACE TRÉSORERIE — CONSULTATION DES SOLDES
            // -----------------------------------------------------------------
            XSLFSlide slide6 = ppt.createSlide();
            dessinerEnTete(slide6, "5. TABLEAU DE BORD DES SOLDES FINANCIERS", "Deux soldes étanches pour une gestion rigoureuse");

            dessinerCarte(slide6, 60, 120, 400, 340, "Solde Général de la Chorale", "Fonctionnement & Projets",
                    "Comprend :\n" +
                    "• Les cotisations ordinaires des membres\n" +
                    "• Les dons libres lors des messes et concerts\n" +
                    "• Les collectes pour uniformes et partitions\n\n" +
                    "Indicateurs affichés en temps réel :\n" +
                    "• Total des fonds collectés\n" +
                    "• Total des décaissements effectués\n" +
                    "• Solde net disponible en caisse");

            dessinerCarte(slide6, 500, 120, 400, 340, "Fonds de Soutien Fraternel", "Entraide & Social",
                    "Comprend exclusivement :\n" +
                    "• Les contributions d'entraide fraternelle\n" +
                    "• Les dons dédiés aux secours santé ou événements familiaux des choristes\n\n" +
                    "Indicateurs affichés en temps réel :\n" +
                    "• Total collecté pour le Fonds de Soutien\n" +
                    "• Total des aides décaissées\n" +
                    "• Solde disponible immédiatement mobilisable");


            // -----------------------------------------------------------------
            // SLIDE 7 : ENREGISTRER UN DÉCAISSEMENT
            // -----------------------------------------------------------------
            XSLFSlide slide7 = ppt.createSlide();
            dessinerEnTete(slide7, "6. ENREGISTRER UN DÉCAISSEMENT DE FONDS", "Possibilité de décaisser sur le Solde Général OU le Fonds de Soutien");

            dessinerCarte(slide7, 60, 120, 400, 340, "Formulaire de Décaissement", "Traçabilité obligatoire",
                    "1. Cliquer sur le bouton '+ Effectuer un décaissement'\n\n" +
                    "2. Sélectionner le type de compte :\n" +
                    "   • Solde Général (dépenses chorale)\n" +
                    "   • Fonds de Soutien (aide sociale)\n\n" +
                    "3. Saisir le Montant en FCFA\n\n" +
                    "4. Indiquer le Nom du Bénéficiaire\n\n" +
                    "5. Préciser le Motif précis (ex: 'Achat partitions Jubilé')\n\n" +
                    "6. Renseigner l'Auteur de l'opération");

            dessinerCarte(slide7, 500, 120, 400, 340, "Impact Comptable Immédiat", "Sécurité contre les découverts",
                    "• Le système vérifie que le solde est suffisant (interdiction formelle de solde négatif).\n\n" +
                    "• Le solde net disponible est recalculé instantanément.\n\n" +
                    "• L'opération est archivée avec date, heure et auteur.\n\n" +
                    "• L'opération apparaît directement dans le rapport Excel officiel téléchargeable.");


            // -----------------------------------------------------------------
            // SLIDE 8 : RECHERCHE DANS L'HISTORIQUE & FILTRES
            // -----------------------------------------------------------------
            XSLFSlide slide8 = ppt.createSlide();
            dessinerEnTete(slide8, "7. HISTORIQUE DES TRANSACTIONS & RECHERCHE", "Recherche multicritère instantanée avec listes déroulantes stylisées");

            dessinerCarte(slide8, 60, 120, 400, 340, "Filtres Disponibles", "Recherche ergonomique",
                    "• Barre de recherche textuelle :\n" +
                    "  Tapez un nom, un prénom ou une référence pour trouver un versement en 1 seconde.\n\n" +
                    "• Filtre par Pupitre :\n" +
                    "  Soprano, Alto, Ténor, Basse, Maestro, Ami / Bienfaiteur.\n\n" +
                    "• Filtre par Rubrique / Événement :\n" +
                    "  Cotisations, Concert 20 Ans, Don Libre, Action sociale, etc.");

            dessinerCarte(slide8, 500, 120, 400, 340, "Détails & Actions par Versement", "Contrôle & Réémission",
                    "Pour chaque versement affiché :\n" +
                    "• Statut 'VALIDÉ' ou 'EN ATTENTE'\n" +
                    "• Date et heure précises\n" +
                    "• Réseau Mobile Money utilisé\n" +
                    "• Bouton 'Voir Reçu' : permet à la trésorière d'afficher et réimprimer ou repartager le reçu officiel à tout moment.");


            // -----------------------------------------------------------------
            // SLIDE 9 : GESTION DES ACTIONS & ÉVÉNEMENTS
            // -----------------------------------------------------------------
            XSLFSlide slide9 = ppt.createSlide();
            dessinerEnTete(slide9, "8. GESTION DYNAMIQUE DES RUBRIQUES & ÉVÉNEMENTS", "Créez et personnalisez les rubriques proposées aux donateurs");

            dessinerCarte(slide9, 60, 120, 400, 340, "Création d'une Nouvelle Entrée", "Sans toucher au code",
                    "1. Ouvrir l'onglet 'Actions & Événements'\n\n" +
                    "2. Sélectionner le Type :\n" +
                    "   • Action Sociale\n" +
                    "   • Action Caritative\n" +
                    "   • Événement (ex: Sortie détente, Concert)\n\n" +
                    "3. Saisir le Titre * (ex: 'Répétition Générale Jubilé')\n\n" +
                    "4. Définir un montant cible et un commentaire explicatif");

            dessinerCarte(slide9, 500, 120, 400, 340, "Affichage Dynamique", "Impact immédiat sur l'accueil",
                    "• Dès qu'une rubrique est activée, elle apparaît automatiquement dans la liste déroulante des fidèles sur la page d'accueil.\n\n" +
                    "• Les commentaires saisis s'affichent sous forme de descriptif guidant le fidèle.\n\n" +
                    "• Possibilité d'activer ou désactiver une rubrique en 1 clic selon la période liturgique.");


            // -----------------------------------------------------------------
            // SLIDE 10 : GÉNÉRATION DES RAPPORTS EXCEL (APACHE POI)
            // -----------------------------------------------------------------
            XSLFSlide slide10 = ppt.createSlide();
            dessinerEnTete(slide10, "9. EXPORTATION DES RAPPORTS COMPTABLES EXCEL", "Fichiers .xlsx multi-feuilles pour le Curé et l'Assemblée Générale");

            dessinerCarte(slide10, 60, 120, 400, 340, "Rapport Global de Trésorerie", "3 Feuilles Complètes",
                    "1. Feuille 1 — Bilan & Soldes :\n" +
                    "   Synthèse des recettes, total des dépenses et solde net de caisse.\n\n" +
                    "2. Feuille 2 — Versements Réalisés :\n" +
                    "   Tableau de tous les versements avec nom, pupitre, rubrique, montant, opérateur et référence.\n\n" +
                    "3. Feuille 3 — Décaissements :\n" +
                    "   Journal exhaustif des sorties de fonds avec motif et bénéficiaire.");

            dessinerCarte(slide10, 500, 120, 400, 340, "Rapport Fonds de Soutien Fraternel", "Feuille Dédiée d'Entraide",
                    "• Synthèse spécifique des contributions sociales\n" +
                    "• Liste des aides fraternelles décaissées\n" +
                    "• Solde social auditable en conformité avec les règles paroissiales\n\n" +
                    "Téléchargement instantané en 1 clic au format standard Microsoft Excel (.xlsx).");


            // -----------------------------------------------------------------
            // SLIDE 11 : ESPACE ADMINISTRATEUR (GESTION DES COMPTES)
            // -----------------------------------------------------------------
            XSLFSlide slide11 = ppt.createSlide();
            dessinerEnTete(slide11, "10. ESPACE ADMINISTRATEUR : GESTION DES COMPTES", "Réservé exclusivement au profil ROLE_ADMIN (admin / Admin@2026)");

            dessinerCarte(slide11, 60, 120, 400, 340, "Visibilité Stricte Admin", "Sécurité garantie",
                    "• L'onglet 'Comptes Trésorières' apparaît UNIQUEMENT pour l'administrateur.\n" +
                    "• Les trésorières ordinaires voient l'onglet 'Soldes & Trésorerie' et ne peuvent pas accéder à ce menu.\n" +
                    "• Guard Angular 'adminGuard' bloquant tout accès direct par URL.\n" +
                    "• Endpoints /api/admin/** protégés par hasRole('ADMIN') côté serveur.");

            dessinerCarte(slide11, 500, 120, 400, 340, "Fonctionnalités Administrateur", "Gestion autonome des accès",
                    "1. Créer une nouvelle Trésorière :\n" +
                    "   Identifiant, nom, téléphone et mot de passe provisoire.\n\n" +
                    "2. Réinitialiser un mot de passe :\n" +
                    "   En cas d'oubli d'une trésorière, redéfinition en 1 clic sans toucher à la base de données.\n\n" +
                    "3. Suspendre ou Réactiver un compte :\n" +
                    "   Bouton d'activation immédiate.");


            // -----------------------------------------------------------------
            // SLIDE 12 : GUIDE PRATIQUE LE DIMANCHE & AUX RÉPÉTITIONS
            // -----------------------------------------------------------------
            XSLFSlide slide12 = ppt.createSlide();
            dessinerEnTete(slide12, "11. GUIDE DE DÉPLOIEMENT LE DIMANCHE & AUX RÉPÉTITIONS", "Les bonnes pratiques pour maximiser l'adoption des fidèles");

            dessinerCarte(slide12, 60, 120, 400, 340, "Pendant les Messes & Concerts", "Présence visible",
                    "• Disposer des supports QR Code plastifiés sur les présentoirs et au dos des livrets de messe.\n\n" +
                    "• Faire une brève annonce liturgique autorisée par le célébrant à la fin de la célébration.\n\n" +
                    "• Disposer 2 jeunes choristes munis de leur smartphone aux sorties pour accompagner les fidèles aînés lors du premier scan.");

            dessinerCarte(slide12, 500, 120, 400, 340, "Pendant les Répétitions", "Rôle des Chefs de Pupitre",
                    "• Les chefs de pupitre ouvrent la page en début de répétition.\n\n" +
                    "• Les choristes règlent leur cotisation directement via Wave en quelques secondes.\n\n" +
                    "• Le pointage se fait en temps réel sur l'écran de la trésorière sans interruption du chant.");


            // -----------------------------------------------------------------
            // SLIDE 13 : CONCLUSION & CONTACTS
            // -----------------------------------------------------------------
            XSLFSlide slide13 = ppt.createSlide();
            dessinerFond(slide13, COLOR_NAVY);

            XSLFTextBox boxFin = slide13.createTextBox();
            boxFin.setAnchor(new Rectangle(60, 80, 840, 380));
            creerParagraphe(boxFin, "CHORALE SALVE REGINA — 20 ANS DE GRÂCE", COLOR_GOLD, 24, true, false);
            creerParagraphe(boxFin, "« Une gestion sainte et transparente au service de la gloire de Dieu »", new Color(203, 213, 225), 14, false, true);

            creerParagraphe(boxFin, "\nInformations & Liens Utiles :", COLOR_WHITE, 16, true, false);
            creerParagraphe(boxFin, "• Application PWA en ligne : https://salve-regina-pwa.onrender.com/accueil", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Espace Sécurisé de Connexion : https://salve-regina-pwa.onrender.com/connexion", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Support Technique & Maintenance : Bureau & Équipe Projet Salve Regina", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Paroisse Saint-Jean • Archidiocèse d'Abidjan, Côte d'Ivoire", COLOR_GOLD, 12, true, false);

            // Enregistrement des fichiers
            File dossierDocs = new File("c:\\francois\\miracleapp\\salve-regina-pwa\\docs");
            if (!dossierDocs.exists()) dossierDocs.mkdirs();

            File outDoc = new File(dossierDocs, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDoc)) {
                ppt.write(fos);
            }

            File dossierArtifact = new File("C:\\Users\\franc\\.gemini\\antigravity\\brain\\930556be-c0df-4d5d-a9fc-b9f0b1535740");
            if (dossierArtifact.exists()) {
                File outArt = new File(dossierArtifact, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
                try (FileOutputStream fos = new FileOutputStream(outArt)) {
                    ppt.write(fos);
                }
            }

            System.out.println("SUCCES_GENERATION_PPTX: " + outDoc.getAbsolutePath());
        }
    }

    // =========================================================================
    // UTILITAIRES GRAPHIQUES SLIDES
    // =========================================================================

    private void dessinerFond(XSLFSlide slide, Color color) {
        XSLFAutoShape bg = slide.createAutoShape();
        bg.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        bg.setAnchor(new Rectangle(0, 0, 960, 540));
        bg.setFillColor(color);
        bg.setLineColor(color);
    }

    private void dessinerEnTete(XSLFSlide slide, String titre, String sousTitre) {
        // Fond général clair
        dessinerFond(slide, COLOR_BG_LIGHT);

        // Bandeau haut bleu nuit
        XSLFAutoShape bandeau = slide.createAutoShape();
        bandeau.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        bandeau.setAnchor(new Rectangle(0, 0, 960, 85));
        bandeau.setFillColor(COLOR_NAVY);
        bandeau.setLineColor(COLOR_NAVY);

        // Liseré or sous bandeau
        XSLFAutoShape lisere = slide.createAutoShape();
        lisere.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        lisere.setAnchor(new Rectangle(0, 85, 960, 4));
        lisere.setFillColor(COLOR_GOLD);
        lisere.setLineColor(COLOR_GOLD);

        // Texte bandeau
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(50, 12, 860, 65));
        creerParagraphe(box, titre, COLOR_WHITE, 19, true, false);
        creerParagraphe(box, sousTitre, new Color(254, 243, 199), 11, false, false);
    }

    private void dessinerCarte(XSLFSlide slide, int x, int y, int w, int h, String titre, String badge, String texte) {
        // Fond carte blanche avec ombre simulée
        XSLFAutoShape carte = slide.createAutoShape();
        carte.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        carte.setAnchor(new Rectangle(x, y, w, h));
        carte.setFillColor(COLOR_CARD_BG);
        carte.setLineColor(new Color(226, 232, 240));

        // Barre accent couleur haute
        XSLFAutoShape barre = slide.createAutoShape();
        barre.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        barre.setAnchor(new Rectangle(x, y, w, 6));
        barre.setFillColor(COLOR_GOLD);
        barre.setLineColor(COLOR_GOLD);

        // Contenu
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(x + 15, y + 15, w - 30, h - 30));
        creerParagraphe(box, titre, COLOR_NAVY, 13, true, false);
        creerParagraphe(box, badge.toUpperCase(), COLOR_GOLD, 9, true, false);
        creerParagraphe(box, "\n" + texte, COLOR_DARK, 10, false, false);
    }

    private void creerParagraphe(XSLFTextBox box, String texte, Color couleur, int taille, boolean gras, boolean italique) {
        XSLFTextParagraph p = box.addNewTextParagraph();
        p.setSpaceAfter(4.0);
        XSLFTextRun r = p.addNewTextRun();
        r.setText(texte);
        r.setFontColor(couleur);
        r.setFontSize((double) taille);
        r.setBold(gras);
        r.setItalic(italique);
        r.setFontFamily("Calibri");
    }
}
