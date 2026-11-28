package ci.salveregina.app;

import org.apache.poi.sl.usermodel.PictureData;
import org.apache.poi.xslf.usermodel.*;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

public class GenerateurPowerPointGuide {

    // Couleurs modernes, ultra-lumineuses et épurées (Design Stitch / Apple / Modern SaaS)
    private static final Color COLOR_BG_PAGE = new Color(248, 250, 252);     // #F8FAFC Fond clair
    private static final Color COLOR_WHITE = Color.WHITE;                    // #FFFFFF Blanc pur
    private static final Color COLOR_CARD_BORDER = new Color(226, 232, 240); // #E2E8F0 Bordure douce
    private static final Color COLOR_TEXT_MAIN = new Color(15, 23, 42);      // #0F172A Noir ardoise
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);  // #64748B Gris neutre
    private static final Color COLOR_PRIMARY = new Color(30, 58, 138);       // #1E3A8A Bleu royal noble
    private static final Color COLOR_GOLD = new Color(217, 119, 6);          // #D97706 Or sacré
    private static final Color COLOR_GOLD_LIGHT = new Color(254, 243, 199);  // #FEF3C7 Fond or pastel
    private static final Color COLOR_EMERALD = new Color(16, 185, 129);      // #10B981 Vert émeraude
    private static final Color COLOR_EMERALD_BG = new Color(209, 250, 229);  // #D1FAE5 Vert pastel
    private static final Color COLOR_BLUE_BG = new Color(224, 231, 255);     // #E0E7FF Bleu pastel
    private static final Color COLOR_ROSE_BG = new Color(255, 228, 230);     // #FFE4E6 Rose pastel
    private static final Color COLOR_AMBER_BG = new Color(254, 243, 199);    // #FEF3C7 Ambre pastel

    @Test
    public void genererPresentationGuideUtilisateur() throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow()) {
            // Format 16:9 moderne (960 x 540 pt)
            ppt.setPageSize(new Dimension(960, 540));

            // =================================================================
            // SLIDE 1 / 5 : COUVERTURE ÉPURÉE, CLAIRE ET LUMINEUSE
            // =================================================================
            XSLFSlide slide1 = ppt.createSlide();
            dessinerFond(slide1, COLOR_WHITE);

            // Pilule dorée supérieure
            dessinerPiluleBadge(slide1, 60, 45, 320, 28, "✦ GRAND JUBILÉ — 20 ANS DE GRÂCE", COLOR_GOLD, COLOR_GOLD_LIGHT);

            // Titre Principal
            XSLFTextBox boxTitre = slide1.createTextBox();
            boxTitre.setAnchor(new Rectangle(60, 85, 840, 110));
            creerParagraphe(boxTitre, "Chorale Salve Regina", COLOR_PRIMARY, 34, true, false);
            creerParagraphe(boxTitre, "Gestion Financière Digitale, Simple & Transparente", COLOR_TEXT_MAIN, 20, true, false);
            creerParagraphe(boxTitre, "« Qui bene cantat, bis orat » • Paroisse Saint-Jean d'Abidjan", COLOR_TEXT_MUTED, 12, false, true);

            // 3 Cartes Flaticon Lumineuses (Aérées et synthétiques)
            dessinerCarteFlaticon(ppt, slide1, 60, 215, 260, 250, "📱", COLOR_PRIMARY, COLOR_BLUE_BG,
                    "Mobile Money en Direct",
                    "PAIEMENT EN 3 CLICS",
                    "• Wave, Orange, MTN & Moov\n" +
                    "• Sans télécharger d'application\n" +
                    "• Règlement fluide en répétition");

            dessinerCarteFlaticon(ppt, slide1, 350, 215, 260, 250, "🧾", COLOR_EMERALD, COLOR_EMERALD_BG,
                    "Reçus Infalsifiables",
                    "TRAÇABILITÉ TOTALE",
                    "• Reçu numérique immédiat\n" +
                    "• Partage 1 clic sur WhatsApp\n" +
                    "• Zéro carnet papier égaré");

            dessinerCarteFlaticon(ppt, slide1, 640, 215, 260, 250, "📊", COLOR_GOLD, COLOR_AMBER_BG,
                    "Comptes Clairs & Excel",
                    "SÉRÉNITÉ PASTORALE",
                    "• Dépenses justifiées obligatoires\n" +
                    "• Export Excel (.xlsx) en 1 clic\n" +
                    "• Prêt pour le Curé et l'A.G.");

            XSLFTextBox boxPied1 = slide1.createTextBox();
            boxPied1.setAnchor(new Rectangle(60, 485, 840, 30));
            creerParagraphe(boxPied1, "Guide Fonctionnel & Pratique • Version 2026 • 5 Diapositives Essentielles", COLOR_TEXT_MUTED, 10, false, false);


            // =================================================================
            // SLIDE 2 / 5 : PARCOURS EN 3 CLICS (AVATAR CHORISTE & DONATEUR)
            // =================================================================
            XSLFSlide slide2 = ppt.createSlide();
            dessinerEnTeteClaire(slide2, "1. Cotiser ou Donner en 3 Clics Simples",
                    "Une expérience fluide sur smartphone : plus de monnaie à chercher ni de files d'attente");

            dessinerCarteFlaticon(ppt, slide2, 60, 125, 260, 350, "AVATAR", COLOR_PRIMARY, COLOR_BLUE_BG,
                    "1. Profil Choriste & Donateur",
                    "ACCÈS SANS INSCRIPTION",
                    "• Scanner le QR Code à l'église ou ouvrir le lien WhatsApp.\n\n" +
                    "• Renseigner son nom et son numéro de téléphone.\n\n" +
                    "• Choisir : Cotisation, Don libre, Uniforme ou Concert.");

            dessinerCarteFlaticon(ppt, slide2, 350, 125, 260, 350, "💳", COLOR_EMERALD, COLOR_EMERALD_BG,
                    "2. Payer avec son Mobile",
                    "WAVE • ORANGE • MTN • MOOV",
                    "• Choisir son montant en FCFA (ex: 2 000, 5 000, 10 000 F).\n\n" +
                    "• Valider sur son téléphone en toute confiance.\n\n" +
                    "• Les fonds sont crédités sur le compte officiel de la chorale.");

            dessinerCarteFlaticon(ppt, slide2, 640, 125, 260, 350, "🧾", COLOR_GOLD, COLOR_AMBER_BG,
                    "3. Reçu WhatsApp",
                    "PREUVE INSTANTANÉE",
                    "• Reçu officiel généré avec référence unique datée.\n\n" +
                    "• Envoi en 1 clic sur WhatsApp à son chef de pupitre.\n\n" +
                    "• Fini les contestations : tout est scellé et archivé.");


            // =================================================================
            // SLIDE 3 / 5 : LA TRÉSORERIE AUX RÉPÉTITIONS
            // =================================================================
            XSLFSlide slide3 = ppt.createSlide();
            dessinerEnTeteClaire(slide3, "2. La Trésorerie aux Répétitions",
                    "Pointage automatique en direct : respect du chant et gestion sereine des espèces");

            dessinerCarteFlaticon(ppt, slide3, 60, 125, 260, 350, "⚡", COLOR_PRIMARY, COLOR_BLUE_BG,
                    "Pointage en Direct",
                    "ZÉRO INTERRUPTION",
                    "• Les paiements des choristes apparaissent instantanément à l'écran.\n\n" +
                    "• Badge 'Validé' vert automatique avec nom et pupitre.\n\n" +
                    "• La répétition continue sans interruption pour les cotisations.");

            dessinerCarteFlaticon(ppt, slide3, 350, 125, 260, 350, "💵", COLOR_EMERALD, COLOR_EMERALD_BG,
                    "Saisie des Espèces",
                    "EN 5 SECONDES",
                    "• Pour ceux qui règlent en liquide :\n\n" +
                    "• La trésorière enregistre l'encaissement en un clic.\n\n" +
                    "• La caisse physique et l'application concordent au centime près.");

            dessinerCarteFlaticon(ppt, slide3, 640, 125, 260, 350, "⚖️", COLOR_GOLD, COLOR_AMBER_BG,
                    "Deux Caisses Étanches",
                    "SÉPARATION TOTALE",
                    "• Caisse Générale :\n" +
                    "  Partitions, sonorisation, uniformes, collations.\n\n" +
                    "• Fonds de Soutien :\n" +
                    "  Solidarité fraternelle (santé, mariages, deuils).");


            // =================================================================
            // SLIDE 4 / 5 : DÉPENSES JUSTIFIÉES & EXPORTS EXCEL EN 1 CLIC
            // =================================================================
            XSLFSlide slide4 = ppt.createSlide();
            dessinerEnTeteClaire(slide4, "3. Maîtrise des Dépenses & Exports Excel",
                    "Rigueur de chaque sortie d'argent et rapports officiels instantanés pour la Paroisse");

            dessinerCarteFlaticonLarge(ppt, slide4, 60, 125, 400, 350, "🛡️", COLOR_ROSE_BG, new Color(225, 29, 72),
                    "Zéro Dépense sans Justificatif",
                    "RIGUEUR & RESPONSABILITÉ",
                    "• Saisie obligatoire du montant, du motif et du bénéficiaire.\n\n" +
                    "• Mention obligatoire du numéro de facture ou du ticket de caisse.\n\n" +
                    "• Débit instantané du solde disponible : aucun risque de découvert.\n\n" +
                    "• Historique complet consultable à tout moment avec horodatage.");

            dessinerCarteFlaticonLarge(ppt, slide4, 500, 125, 400, 350, "📈", COLOR_EMERALD_BG, COLOR_EMERALD,
                    "Exports Excel (.xlsx) en 1 Clic",
                    "DOCUMENTS OFFICIELS PRÊTS",
                    "• Export Caisse Générale :\n" +
                    "  Grand Livre complet des recettes et dépenses avec totaux nets.\n\n" +
                    "• Export Fonds de Soutien :\n" +
                    "  Bilan nominatif dédié pour la Présidence et les Anciens.\n\n" +
                    "• Fini les nuits de calculs : document propre pour le Père Curé.");


            // =================================================================
            // SLIDE 5 / 5 : SÉCURITÉ, CLÔTURE & INSTALLATION PWA (AVATAR TRÉSORIÈRE)
            // =================================================================
            XSLFSlide slide5 = ppt.createSlide();
            dessinerEnTeteClaire(slide5, "4. Gouvernance, Clôture & Installation",
                    "Confiance pastorale, transition sereine de bureau et adoption facile sur smartphone");

            dessinerCarteFlaticon(ppt, slide5, 60, 125, 260, 350, "AVATAR_TRESORIERE", COLOR_PRIMARY, COLOR_BLUE_BG,
                    "Rôles & Accès Trésorière",
                    "GOUVERNANCE SEREINE",
                    "• Espace Trésorière :\n" +
                    "  Saisie des entrées/sorties et consultation des soldes.\n\n" +
                    "• Espace Administrateur :\n" +
                    "  Création et renouvellement sécurisé des accès des trésorières.\n\n" +
                    "• Confidentialité totale des données.");

            dessinerCarteFlaticon(ppt, slide5, 350, 125, 260, 350, "🕊️", COLOR_EMERALD, COLOR_EMERALD_BG,
                    "Clôture Périodique",
                    "CONFIANCE DURABLE",
                    "• Rapprochement infalsifiable :\n" +
                    "  (Recettes) - (Dépenses) = Argent Réel en caisse et sur Wave Pro.\n\n" +
                    "• Procès-verbal officiel cosigné par la Trésorière et le Président.\n\n" +
                    "• Sérénité absolue devant la communauté.");

            dessinerCarteFlaticon(ppt, slide5, 640, 125, 260, 350, "📲", COLOR_GOLD, COLOR_AMBER_BG,
                    "Sur Smartphone en 2 Clics",
                    "SANS APPLICATION LOURDE",
                    "• Sur Android (Chrome) :\n" +
                    "  Menu 3 points -> 'Installer l'application'.\n\n" +
                    "• Sur iPhone (Safari) :\n" +
                    "  Partager -> 'Sur l'écran d'accueil'.\n\n" +
                    "• L'icône Salve Regina est prête sur le téléphone !");


            // Enregistrement des fichiers PPTX (Mise à jour locale uniquement sans déploiement)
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

            System.out.println("SUCCES_GENERATION_5_SLIDES_AVEC_AVATARS: " + outDoc5.getAbsolutePath());
        }
    }

    // =========================================================================
    // UTILITAIRES GRAPHIQUES ÉPURÉS & FLATICONS
    // =========================================================================

    private void dessinerFond(XSLFSlide slide, Color color) {
        XSLFAutoShape bg = slide.createAutoShape();
        bg.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        bg.setAnchor(new Rectangle(0, 0, 960, 540));
        bg.setFillColor(color);
        bg.setLineColor(color);
    }

    private void dessinerEnTeteClaire(XSLFSlide slide, String titre, String sousTitre) {
        // Fond de page blanc crème épuré
        dessinerFond(slide, COLOR_BG_PAGE);

        // Bandeau haut blanc avec fine bordure basse
        XSLFAutoShape bandeau = slide.createAutoShape();
        bandeau.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        bandeau.setAnchor(new Rectangle(0, 0, 960, 90));
        bandeau.setFillColor(COLOR_WHITE);
        bandeau.setLineColor(new Color(241, 245, 249));

        // Ligne d'accent or discrète
        XSLFAutoShape ligne = slide.createAutoShape();
        ligne.setShapeType(org.apache.poi.sl.usermodel.ShapeType.RECT);
        ligne.setAnchor(new Rectangle(0, 90, 960, 2));
        ligne.setFillColor(COLOR_GOLD);
        ligne.setLineColor(COLOR_GOLD);

        // Textes d'en-tête
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(50, 15, 860, 65));
        creerParagraphe(box, titre, COLOR_TEXT_MAIN, 20, true, false);
        creerParagraphe(box, sousTitre, COLOR_TEXT_MUTED, 11, false, false);
    }

    private void dessinerPiluleBadge(XSLFSlide slide, int x, int y, int w, int h, String texte, Color couleurTexte, Color couleurFond) {
        XSLFAutoShape pilule = slide.createAutoShape();
        pilule.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        pilule.setAnchor(new Rectangle(x, y, w, h));
        pilule.setFillColor(couleurFond);
        pilule.setLineColor(new Color(251, 191, 36));

        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(x + 10, y + 2, w - 20, h - 4));
        creerParagraphe(box, texte, couleurTexte, 10, true, false);
    }

    private void dessinerCarteFlaticon(XMLSlideShow ppt, XSLFSlide slide, int x, int y, int w, int h,
                                       String iconeChar, Color couleurIcone, Color couleurFondIcone,
                                       String titre, String badge, String texte) throws Exception {

        XSLFAutoShape carte = slide.createAutoShape();
        carte.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        carte.setAnchor(new Rectangle(x, y, w, h));
        carte.setFillColor(COLOR_WHITE);
        carte.setLineColor(COLOR_CARD_BORDER);

        // Générer le Flaticon PNG haute résolution circulaire (avec support avatar vectoriel)
        byte[] iconeBytes = creerImageFlaticon(iconeChar, couleurIcone, couleurFondIcone);
        XSLFPictureData picData = ppt.addPicture(iconeBytes, PictureData.PictureType.PNG);
        XSLFPictureShape pic = slide.createPicture(picData);
        pic.setAnchor(new Rectangle(x + 20, y + 20, 48, 48));

        // Textes de la carte
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(x + 20, y + 78, w - 40, h - 90));
        creerParagraphe(box, badge.toUpperCase(), couleurIcone, 9, true, false);
        creerParagraphe(box, titre, COLOR_TEXT_MAIN, 13, true, false);
        creerParagraphe(box, "\n" + texte, COLOR_TEXT_MUTED, 10, false, false);
    }

    private void dessinerCarteFlaticonLarge(XMLSlideShow ppt, XSLFSlide slide, int x, int y, int w, int h,
                                            String iconeChar, Color couleurFondIcone, Color couleurIcone,
                                            String titre, String badge, String texte) throws Exception {

        XSLFAutoShape carte = slide.createAutoShape();
        carte.setShapeType(org.apache.poi.sl.usermodel.ShapeType.ROUND_RECT);
        carte.setAnchor(new Rectangle(x, y, w, h));
        carte.setFillColor(COLOR_WHITE);
        carte.setLineColor(COLOR_CARD_BORDER);

        byte[] iconeBytes = creerImageFlaticon(iconeChar, couleurIcone, couleurFondIcone);
        XSLFPictureData picData = ppt.addPicture(iconeBytes, PictureData.PictureType.PNG);
        XSLFPictureShape pic = slide.createPicture(picData);
        pic.setAnchor(new Rectangle(x + 24, y + 24, 52, 52));

        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle(x + 24, y + 86, w - 48, h - 96));
        creerParagraphe(box, badge.toUpperCase(), couleurIcone, 9, true, false);
        creerParagraphe(box, titre, COLOR_TEXT_MAIN, 14, true, false);
        creerParagraphe(box, "\n" + texte, COLOR_TEXT_MUTED, 10, false, false);
    }

    private byte[] creerImageFlaticon(String symbole, Color couleurSymbole, Color couleurFond) throws Exception {
        int taille = 128;
        BufferedImage img = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        // Rendu ultra-net et antialiasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fond cercle pastel
        Shape cercleExterieur = new Ellipse2D.Double(4, 4, taille - 8, taille - 8);
        g2.setColor(couleurFond);
        g2.fill(cercleExterieur);

        // Bordure délicate
        g2.setColor(couleurSymbole);
        g2.setStroke(new BasicStroke(3.0f));
        g2.draw(cercleExterieur);

        if ("AVATAR".equals(symbole)) {
            // Dessin vectoriel Flaticon Avatar Choriste / Donateur
            g2.setColor(couleurSymbole);
            int rTete = 22;
            g2.fillOval(taille / 2 - rTete, 24, 2 * rTete, 2 * rTete);

            Shape oldClip = g2.getClip();
            g2.clip(new Ellipse2D.Double(6, 6, taille - 12, taille - 12));
            g2.fillOval(taille / 2 - 38, 72, 76, 60);
            g2.setClip(oldClip);
        } else if ("AVATAR_TRESORIERE".equals(symbole)) {
            // Dessin vectoriel Flaticon Avatar Trésorière
            g2.setColor(couleurSymbole);
            int rTete = 20;
            g2.fillOval(taille / 2 - rTete, 28, 2 * rTete, 2 * rTete);
            g2.fillOval(taille / 2 - 11, 16, 22, 18);

            Shape oldClip = g2.getClip();
            g2.clip(new Ellipse2D.Double(6, 6, taille - 12, taille - 12));
            g2.fillOval(taille / 2 - 36, 72, 72, 58);
            g2.setClip(oldClip);
        } else {
            // Glyphe / Icône centré
            g2.setColor(couleurSymbole);
            Font font = new Font("Segoe UI Emoji", Font.BOLD, 54);
            g2.setFont(font);

            FontMetrics fm = g2.getFontMetrics();
            int strWidth = fm.stringWidth(symbole);
            int x = (taille - strWidth) / 2;
            int y = ((taille - fm.getHeight()) / 2) + fm.getAscent() + 2;

            g2.drawString(symbole, x, y);
        }

        g2.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    private void creerParagraphe(XSLFTextBox box, String texte, Color couleur, int taille, boolean gras, boolean italique) {
        XSLFTextParagraph p = box.addNewTextParagraph();
        p.setSpaceAfter(3.0);
        XSLFTextRun r = p.addNewTextRun();
        r.setText(texte);
        r.setFontColor(couleur);
        r.setFontSize((double) taille);
        r.setBold(gras);
        r.setItalic(italique);
        r.setFontFamily("Segoe UI");
    }
}
