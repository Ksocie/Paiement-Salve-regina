package ci.salveregina.app;

import org.apache.poi.xslf.usermodel.*;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;

public class GenerateurPowerPointGuide {

    // Palette de couleurs solennelle et moderne
    private static final Color COLOR_NAVY = new Color(26, 54, 93);        // #1A365D Bleu Marial profond
    private static final Color COLOR_GOLD = new Color(214, 158, 46);      // #D69E2E Or noble sacré
    private static final Color COLOR_DARK = new Color(30, 41, 59);        // #1E293B Texte sombre
    private static final Color COLOR_MUTED = new Color(100, 116, 139);    // #64748B Gris neutre
    private static final Color COLOR_BG_LIGHT = new Color(248, 250, 252); // #F8FAFC Fond clair
    private static final Color COLOR_WHITE = Color.WHITE;
    private static final Color COLOR_CARD_BG = Color.WHITE;
    private static final Color COLOR_AMBER_BG = new Color(254, 243, 199); // #FEF3C7 Ambre pastel
    private static final Color COLOR_EMERALD = new Color(16, 185, 129);   // #10B981 Vert validation

    @Test
    public void genererPresentationGuideUtilisateur() throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow()) {
            // Format 16:9 moderne (960 x 540 pt)
            ppt.setPageSize(new Dimension(960, 540));

            // =================================================================
            // SLIDE 1 / 5 : VISION, VOCATION & JUBILÉ
            // =================================================================
            XSLFSlide slide1 = ppt.createSlide();
            dessinerFond(slide1, COLOR_NAVY);

            // Devise
            XSLFTextBox boxDevise = slide1.createTextBox();
            boxDevise.setAnchor(new Rectangle(60, 40, 840, 25));
            creerParagraphe(boxDevise, "« QUI BENE CANTAT, BIS ORAT » • SAINT AUGUSTIN", COLOR_GOLD, 11, true, false);

            // Titre Principal
            XSLFTextBox boxTitre = slide1.createTextBox();
            boxTitre.setAnchor(new Rectangle(60, 85, 840, 130));
            creerParagraphe(boxTitre, "GESTION FINANCIÈRE DIGITALE & TRANSPARENTE", COLOR_WHITE, 30, true, false);
            creerParagraphe(boxTitre, "Chorale Salve Regina • Paroisse Saint-Jean d'Abidjan", COLOR_GOLD, 18, true, false);
            creerParagraphe(boxTitre, "Célébration du Grand Jubilé des 20 Ans de Grâce (2006 - 2026)", new Color(203, 213, 225), 12, false, false);

            // 3 piliers fondateurs en cartes horizontales
            dessinerCartePlein(slide1, 60, 240, 260, 200, "1. Simplicité Totale", "Mobile Money",
                    "Cotisations et dons par Wave, Orange, MTN ou Moov en 3 clics, sans installer d'application lourde.");

            dessinerCartePlein(slide1, 350, 240, 260, 200, "2. Traçabilité Absolue", "Reçus Numériques",
                    "Chaque franc collecté génère un reçu officiel scellé avec QR Code, partageable sur WhatsApp.");

            dessinerCartePlein(slide1, 640, 240, 260, 200, "3. Sérénité Fraternelle", "Transparence",
                    "Maîtrise des dépenses, rapports Excel en 1 clic pour le Curé, zéro contestation aux réunions.");

            XSLFTextBox boxPied1 = slide1.createTextBox();
            boxPied1.setAnchor(new Rectangle(60, 475, 840, 30));
            creerParagraphe(boxPied1, "Présentation Synthétique Métier & Fonctionnelle • 5 Diapositives Essentielles • Version Officielle 2026", new Color(148, 163, 184), 10, false, false);


            // =================================================================
            // SLIDE 2 / 5 : LE PARCOURS DONATEUR & CHORISTE (3 CLICS)
            // =================================================================
            XSLFSlide slide2 = ppt.createSlide();
            dessinerEnTete(slide2, "1. LE PARCOURS DONATEUR & CHORISTE", "Verser sa cotisation ou faire un don en toute confiance et en 3 clics");

            dessinerCarte(slide2, 60, 120, 260, 340, "Étape 1 : Accès & Choix", "Sans compte requis",
                    "• Scanner le QR Code officiel sur la feuille de messe ou la porte de répétition.\n\n" +
                    "• Indiquer son Nom & Prénoms et son téléphone.\n\n" +
                    "• Choisir sa rubrique :\n" +
                    "   - Cotisation mensuelle ordinaire\n" +
                    "   - Don libre ou Offrande de messe\n" +
                    "   - Concert du Jubilé des 20 Ans\n" +
                    "   - Projet Nouvel Uniforme.");

            dessinerCarte(slide2, 350, 120, 260, 340, "Étape 2 : Règlement Mobile", "Wave • Orange • MTN • Moov",
                    "• Saisir ou sélectionner le montant en FCFA (ex: 2 000, 5 000, 10 000 F).\n\n" +
                    "• Choisir son opérateur Mobile Money habituel.\n\n" +
                    "• Confirmer la transaction sur son téléphone en toute sécurité.\n\n" +
                    "• L'argent arrive directement sur le compte officiel de la chorale.");

            dessinerCarte(slide2, 640, 120, 260, 340, "Étape 3 : Reçu Numérique", "Preuve Infalsifiable",
                    "• Affichage immédiat du reçu officiel avec référence unique datée (ex: SR-2026-1042).\n\n" +
                    "• Bouton de partage WhatsApp en 1 clic pour transmettre la confirmation à son chef de pupitre.\n\n" +
                    "• Téléchargeable en PDF pour ses archives personnelles.\n\n" +
                    "• Fini les reçus papier perdus !");


            // =================================================================
            // SLIDE 3 / 5 : LE QUOTIDIEN DE LA TRÉSORIÈRE AUX RÉPÉTITIONS
            // =================================================================
            XSLFSlide slide3 = ppt.createSlide();
            dessinerEnTete(slide3, "2. LE QUOTIDIEN DE LA TRÉSORIÈRE", "Suivi en direct pendant les répétitions et encaissement des espèces");

            dessinerCarte(slide3, 60, 120, 260, 340, "Suivi en Temps Réel", "Pendant les Chants",
                    "• Dès qu'un choriste paie depuis sa place, l'opération apparaît instantanément sur l'écran de la trésorière.\n\n" +
                    "• Statut 'Validé' certifié avec le nom du choriste et son pupitre (Soprano, Alto, Ténor, Basse).\n\n" +
                    "• Plus besoin d'interrompre les répétitions pour faire l'appel des cotisations.");

            dessinerCarte(slide3, 350, 120, 260, 340, "Gestion des Espèces", "Saisie Rapide en 1 Clic",
                    "• Pour les choristes qui préfèrent régler en argent liquide :\n\n" +
                    "• La trésorière enregistre l'encaissement en 5 secondes dans l'application.\n\n" +
                    "• Le reçu est généré et la caisse physique est immédiatement synchronisée.\n\n" +
                    "• Zéro risque d'écart ou d'oubli de comptage.");

            dessinerCarte(slide3, 640, 120, 260, 340, "Étanchéité des Deux Fonds", "Séparation Stricte",
                    "• Caisse Générale :\n" +
                    "   Cotisations ordinaires, partitions, sono, uniformes, collations.\n\n" +
                    "• Fonds de Soutien (Présidence & Anciens) :\n" +
                    "   Dédié à la solidarité fraternelle (maladie, naissances, mariages, deuils).\n\n" +
                    "• Aucun mélange d'argent entre les deux comptes !");


            // =================================================================
            // SLIDE 4 / 5 : MAÎTRISE DES DÉPENSES & EXPORTS EXCEL EN 1 CLIC
            // =================================================================
            XSLFSlide slide4 = ppt.createSlide();
            dessinerEnTete(slide4, "3. MAÎTRISE DES DÉPENSES & EXPORTS EXCEL", "Une gestion rigoureuse de chaque franc décaissé et des bilans instantanés");

            dessinerCarte(slide4, 60, 120, 400, 340, "Décaissements Rigoureux & Justifiés", "Traçabilité des Dépenses",
                    "1. Règle d'or de la chorale :\n" +
                    "   Aucun décaissement n'est effectué sans motif précis et sans pièce justificative.\n\n" +
                    "2. Saisie détaillée :\n" +
                    "   - Montant exact décaissé en FCFA\n" +
                    "   - Motif précis (ex: Achat de pupitres, transport concert, collation)\n" +
                    "   - Nom du bénéficiaire ou du fournisseur\n" +
                    "   - Référence du reçu ou de la facturette.\n\n" +
                    "3. Débit immédiat :\n" +
                    "   Le solde disponible restant est mis à jour en direct pour éviter tout découvert imprévu.");

            dessinerCarte(slide4, 500, 120, 400, 340, "Deux Exports Excel (.xlsx) en 1 Clic", "Documents Prêts pour la Paroisse",
                    "1. Export Caisse Générale (.xlsx) :\n" +
                    "   Bilan complet des recettes, dépenses et soldes nets. Historique exhaustif avec dates et donateurs.\n\n" +
                    "2. Export Fonds de Soutien (.xlsx) :\n" +
                    "   Rapport spécifique pour la Présidence et les Anciens, détaillant chaque soutien accordé et chaque contribution reçue.\n\n" +
                    "3. Clarté pastorale :\n" +
                    "   Fini les nuits blanches de calculs manuels : un document propre et officiel prêt pour le Curé et l'Assemblée Générale.");


            // =================================================================
            // SLIDE 5 / 5 : SÉCURITÉ, CLÔTURE & INSTALLATION SMARTPHONE (PWA)
            // =================================================================
            XSLFSlide slide5 = ppt.createSlide();
            dessinerEnTete(slide5, "4. GOUVERNANCE, CLÔTURE & INSTALLATION PWA", "Confiance fraternelle, passation sereine et adoption facile par tous");

            dessinerCarte(slide5, 60, 120, 260, 340, "Sécurité des Rôles", "Discrétion & Rigueur",
                    "• Rôle Trésorière :\n" +
                    "   Saisie des entrées/sorties, suivi des soldes et téléchargement des exports Excel.\n\n" +
                    "• Rôle Administrateur :\n" +
                    "   Création et réinitialisation sécurisée des accès des trésorières lors des changements de mandat au bureau.\n\n" +
                    "• Données confidentielles protégées.");

            dessinerCarte(slide5, 350, 120, 260, 340, "La Clôture Périodique", "Paix & Transparence",
                    "• Concordance parfaite :\n" +
                    "   (Recettes) - (Dépenses) = Solde Réel en caisse et sur Wave Pro.\n\n" +
                    "• Procès-verbal officiel cosigné par la Trésorière et le Président.\n\n" +
                    "• Présentation sereine devant le Curé et la communauté paroissiale : la rigueur au service de la foi.");

            dessinerCarte(slide5, 640, 120, 260, 340, "Installation Smartphone", "Sur l'Écran d'Accueil",
                    "• Sans passer par Google Play ni App Store :\n\n" +
                    "• Sur Android (Chrome) :\n" +
                    "   Menu 3 points -> 'Installer l'application'.\n\n" +
                    "• Sur iPhone (Safari) :\n" +
                    "   Bouton Partager -> 'Sur l'écran d'accueil'.\n\n" +
                    "• L'icône de la Chorale Salve Regina est prête pour chaque répétition !");

            // Enregistrement des fichiers PPTX
            File dossierDocs = new File("c:\\francois\\miracleapp\\salve-regina-pwa\\docs");
            if (!dossierDocs.exists()) dossierDocs.mkdirs();

            File outDoc5 = new File(dossierDocs, "PRESENTATION_SALVE_REGINA_5_SLIDES.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDoc5)) {
                ppt.write(fos);
            }

            File outDocGuide = new File(dossierDocs, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDocGuide)) {
                ppt.write(fos);
            }

            File outDocFonct = new File(dossierDocs, "GUIDE_FONCTIONNEL_SALVE_REGINA.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDocFonct)) {
                ppt.write(fos);
            }

            File dossierArtifact = new File("C:\\Users\\franc\\.gemini\\antigravity\\brain\\930556be-c0df-4d5d-a9fc-b9f0b1535740");
            if (dossierArtifact.exists()) {
                File outArt5 = new File(dossierArtifact, "PRESENTATION_SALVE_REGINA_5_SLIDES.pptx");
                try (FileOutputStream fos = new FileOutputStream(outArt5)) {
                    ppt.write(fos);
                }
                File outArtGuide = new File(dossierArtifact, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
                try (FileOutputStream fos = new FileOutputStream(outArtGuide)) {
                    ppt.write(fos);
                }
            }

            System.out.println("SUCCES_GENERATION_5_SLIDES: " + outDoc5.getAbsolutePath());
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
        XSLFAutoShape carte = slide.createAutoShape();
        carte.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        carte.setAnchor(new Rectangle(x, y, w, h));
        carte.setFillColor(COLOR_CARD_BG);
        carte.setLineColor(new Color(226, 232, 240));

        // Barre d'accentuation or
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

    private void dessinerCartePlein(XSLFSlide slide, int x, int y, int w, int h, String titre, String badge, String texte) {
        XSLFAutoShape carte = slide.createAutoShape();
        carte.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        carte.setAnchor(new Rectangle(x, y, w, h));
        carte.setFillColor(new Color(30, 64, 175)); // Bleu vif soutenu
        carte.setLineColor(COLOR_GOLD);

        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(x + 15, y + 15, w - 30, h - 30));
        creerParagraphe(box, titre, COLOR_GOLD, 14, true, false);
        creerParagraphe(box, badge.toUpperCase(), COLOR_AMBER_BG, 9, true, false);
        creerParagraphe(box, "\n" + texte, COLOR_WHITE, 11, false, false);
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
