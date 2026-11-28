package ci.salveregina.app;

import org.apache.poi.xslf.usermodel.*;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;

public class GenerateurPowerPointGuide {

    // Couleurs de la charte graphique fonctionnelle
    private static final Color COLOR_NAVY = new Color(26, 54, 93);        // #1A365D Bleu Marial profond
    private static final Color COLOR_GOLD = new Color(214, 158, 46);      // #D69E2E Or noble sacré
    private static final Color COLOR_DARK = new Color(30, 41, 59);        // #1E293B Texte sombre
    private static final Color COLOR_MUTED = new Color(100, 116, 139);    // #64748B Gris neutre
    private static final Color COLOR_BG_LIGHT = new Color(248, 250, 252); // #F8FAFC Fond clair
    private static final Color COLOR_WHITE = Color.WHITE;
    private static final Color COLOR_CARD_BG = Color.WHITE;
    private static final Color COLOR_EMERALD = new Color(16, 185, 129);   // #10B981 Vert validation
    private static final Color COLOR_ROSE = new Color(225, 29, 72);       // #E11D48 Rose dépense

    @Test
    public void genererPresentationGuideUtilisateur() throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow()) {
            // Format écran large 16:9 moderne (960 x 540 pt)
            ppt.setPageSize(new Dimension(960, 540));

            // =================================================================
            // SLIDE 1 : COUVERTURE & VISION FONCTIONNELLE
            // =================================================================
            XSLFSlide slide1 = ppt.createSlide();
            dessinerFond(slide1, COLOR_NAVY);

            XSLFTextBox boxDevise = slide1.createTextBox();
            boxDevise.setAnchor(new Rectangle(60, 45, 840, 25));
            creerParagraphe(boxDevise, "« QUI BENE CANTAT, BIS ORAT » • SAINT AUGUSTIN", COLOR_GOLD, 11, true, false);

            XSLFTextBox boxTitre = slide1.createTextBox();
            boxTitre.setAnchor(new Rectangle(60, 95, 840, 140));
            creerParagraphe(boxTitre, "GESTION FINANCIÈRE DIGITALE & TRANSPARENTE", COLOR_WHITE, 32, true, false);
            creerParagraphe(boxTitre, "Guide Pratique & Fonctionnel de l'Application Salve Regina", COLOR_GOLD, 18, true, false);
            creerParagraphe(boxTitre, "Paroisse Saint-Jean • Célébration du Grand Jubilé des 20 Ans de Grâce (2006 - 2026)", new Color(203, 213, 225), 12, false, false);

            // Encadré de synthèse fonctionnelle
            XSLFTextBox boxResume = slide1.createTextBox();
            boxResume.setAnchor(new Rectangle(60, 275, 840, 110));
            boxResume.setFillColor(new Color(254, 243, 199)); // Ambre pastel
            creerParagraphe(boxResume, "OBJECTIF PASTORAL : UNE GESTION DIGNE, SEREINE ET TRANSPARENTE", new Color(180, 83, 9), 13, true, false);
            creerParagraphe(boxResume, "• Simplifier les cotisations et offrandes des choristes et fidèles grâce au Mobile Money (Wave, Orange, MTN, Moov).\n" +
                    "• Supprimer définitivement la lourdeur des carnets de reçus papier et le risque d'oubli.\n" +
                    "• Offrir à la Trésorière un suivi instantané de la caisse, des dépenses justifiées et des exports Excel en un clic.", COLOR_DARK, 11, false, false);

            XSLFTextBox boxPied1 = slide1.createTextBox();
            boxPied1.setAnchor(new Rectangle(60, 455, 840, 40));
            creerParagraphe(boxPied1, "Document officiel destiné au Conseil Paroissial, au Comité Directeur, aux Trésorières, Choristes et Donateurs • Version 2026", new Color(203, 213, 225), 10, false, false);


            // =================================================================
            // SLIDE 2 : POURQUOI CETTE APPLICATION ? LES BÉNÉFICES CONCRETS
            // =================================================================
            XSLFSlide slide2 = ppt.createSlide();
            dessinerEnTete(slide2, "1. POURQUOI CETTE APPLICATION ? LES BÉNÉFICES CONCRETS", "Une réponse moderne aux défis de la gestion financière paroissiale");

            dessinerCarte(slide2, 60, 120, 260, 340, "Les Défis d'Hier", "Gestion Manuelle",
                    "• Carnets de reçus papier égarés ou abîmés.\n\n" +
                    "• Longues files d'attente pendant les répétitions pour régler sa cotisation.\n\n" +
                    "• Risques liés au maniement de sommes importantes en espèces.\n\n" +
                    "• Calculs fastidieux en fin de mois pour établir les bilans.");

            dessinerCarte(slide2, 350, 120, 260, 340, "Les Solutions d'Aujourd'hui", "Paiement Mobile Money",
                    "• Versement en 3 clics via Wave, Orange, MTN ou Moov depuis son téléphone.\n\n" +
                    "• Reçu numérique immédiat avec QR Code infalsifiable.\n\n" +
                    "• Pointage automatique et instantané des cotisations par pupitre.\n\n" +
                    "• Possibilité de verser à tout moment, même à distance.");

            dessinerCarte(slide2, 640, 120, 260, 340, "La Sérénité Fraternelle", "Confiance & Transparence",
                    "• Traçabilité absolue : chaque franc collecté est enregistré à la seconde près.\n\n" +
                    "• Aucune contestation possible sur les versements effectués.\n\n" +
                    "• Rapports financiers prêts pour le Curé et l'Assemblée Générale.\n\n" +
                    "• Plus de temps consacré à la louange et au chant liturgique !");


            // =================================================================
            // SLIDE 3 : LE PARCOURS DONATEUR & FIDÈLE
            // =================================================================
            XSLFSlide slide3 = ppt.createSlide();
            dessinerEnTete(slide3, "2. LE PARCOURS DONATEUR & BIENFAITEUR", "Faire une offrande ou soutenir un projet paroissial en toute simplicité");

            dessinerCarte(slide3, 60, 120, 260, 340, "Étape 1 : Accès Immédiat", "Sans inscription",
                    "• Aucun mot de passe ni compte à créer pour le donateur.\n\n" +
                    "• Scanner le QR Code affiché sur les dépliants ou les affiches à l'église.\n\n" +
                    "• Ou cliquer sur le lien partagé sur WhatsApp ou sur le site de la chorale.\n\n" +
                    "• La page s'ouvre instantanément sur n'importe quel smartphone.");

            dessinerCarte(slide3, 350, 120, 260, 340, "Étape 2 : Choix du Don", "Affectation Claire",
                    "• Indiquer son Nom & Prénoms et son contact téléphonique.\n\n" +
                    "• Sélectionner la rubrique concernée :\n" +
                    "   - Don libre ou Offrande de messe\n" +
                    "   - Concert du Grand Jubilé des 20 Ans\n" +
                    "   - Projet Nouvel Uniforme de la chorale\n\n" +
                    "• Saisir le montant souhaité (ex: 2 000, 5 000, 20 000 F).");

            dessinerCarte(slide3, 640, 120, 260, 340, "Étape 3 : Paiement Sécurisé", "Validation Instantanée",
                    "• Choisir son opérateur habituel : Wave, Orange Money, MTN ou Moov.\n\n" +
                    "• Confirmer la transaction sur son application mobile.\n\n" +
                    "• L'argent est transféré sur le compte officiel de la chorale.\n\n" +
                    "• La page affiche aussitôt votre Reçu Numérique Officiel.");


            // =================================================================
            // SLIDE 4 : LE PARCOURS CHORISTE & GESTION DES PUPITRES
            // =================================================================
            XSLFSlide slide4 = ppt.createSlide();
            dessinerEnTete(slide4, "3. LE PARCOURS CHORISTE & LA VIE DU PUPITRE", "Un suivi personnalisé et bienveillant des engagements statutaires");

            dessinerCarte(slide4, 60, 120, 400, 340, "Identification par Pupitre", "Soprano • Alto • Ténor • Basse",
                    "1. Rôle du pupitre :\n" +
                    "   Chaque membre sélectionne sa voix lors du versement.\n\n" +
                    "2. Clarté des engagements :\n" +
                    "   Le système distingue automatiquement les cotisations mensuelles ordinaires, les contributions pour uniformes et les événements musicaux.\n\n" +
                    "3. Rapprochement avec le chef de pupitre :\n" +
                    "   Le chef de pupitre peut suivre l'état global de participation de sa section pour encourager la fraternité sans stigmatisation.");

            dessinerCarte(slide4, 500, 120, 400, 340, "Le Reçu Numérique du Choriste", "Téléchargeable & Partageable",
                    "1. Preuve irréfutable :\n" +
                    "   Chaque reçu porte un numéro unique (ex: SR-2026-1048) avec la date, l'heure exacte et le motif rattaché.\n\n" +
                    "2. Partage WhatsApp en 1 Clic :\n" +
                    "   Le choriste peut envoyer directement son reçu à sa trésorière de pupitre en un clic.\n\n" +
                    "3. Fini les doublons :\n" +
                    "   Les contestations du type « J'avais déjà donné le mois passé » disparaissent grâce à l'historique précis.");


            // =================================================================
            // SLIDE 5 : LE FONDS DE SOUTIEN (PRÉSIDENCE & ANCIENS)
            // =================================================================
            XSLFSlide slide5 = ppt.createSlide();
            dessinerEnTete(slide5, "4. LE FONDS DE SOUTIEN (PRÉSIDENCE & ANCIENS)", "Une ligne dédiée exclusivement à la solidarité et à l'entraide fraternelle");

            dessinerCarte(slide5, 60, 120, 400, 340, "Vocation Pastorale du Fonds", "Solidarité Liturgique",
                    "• Initié pour rassembler la Présidence, les anciens Présidents, Vice-Présidents et bienfaiteurs majeurs.\n\n" +
                    "• Assurer une caisse d'entraide réactive face aux événements de la vie :\n" +
                    "   - Secours maladie ou hospitalisation d'un membre\n" +
                    "   - Célébrations heureuses (mariages, baptêmes, naissances)\n" +
                    "   - Soutien aux familles en cas de deuil.\n\n" +
                    "• Règle d'or : Ce fonds ne finance JAMAIS les dépenses courantes de la chorale.");

            dessinerCarte(slide5, 500, 120, 400, 340, "Gestion Étanche & Transparente", "Séparation Absolue des Comptes",
                    "• Suivi séparé dans l'application :\n" +
                    "   La carte 'Fonds de Soutien' affiche en permanence le montant total collecté, le total des aides accordées et le solde net disponible.\n\n" +
                    "• Export Excel dédié :\n" +
                    "   D'un simple clic sur 'Exporter en Excel', la Trésorière obtient le bilan nominatif des donateurs et des soutiens octroyés.\n\n" +
                    "• Clarté devant les donateurs : Chaque franc versé pour la solidarité va à 100% à la solidarité.");


            // =================================================================
            // SLIDE 6 : LE QUOTIDIEN DE LA TRÉSORIÈRE AUX RÉPÉTITIONS
            // =================================================================
            XSLFSlide slide6 = ppt.createSlide();
            dessinerEnTete(slide6, "5. LE TRAVAIL DE LA TRÉSORIÈRE AUX RÉPÉTITIONS", "Fluidité, rapidité et arrêt des interruptions pendant les répétitions");

            dessinerCarte(slide6, 60, 120, 400, 340, "Pendant la Répétition du Samedi", "Pointage en Temps Réel",
                    "• Dès qu'un choriste effectue son paiement Wave ou Orange Money depuis sa place, la transaction apparaît immédiatement à l'écran de la trésorière avec le badge 'Validé'.\n\n" +
                    "• Plus besoin d'attendre la pause ou de faire la queue pour régler sa cotisation.\n\n" +
                    "• La trésorière peut se concentrer sur son rôle de chantre au lieu de manipuler de l'argent et des bouts de papier.");

            dessinerCarte(slide6, 500, 120, 400, 340, "Pour les Règlements en Espèces", "Saisie Simplifiée en 1 Clic",
                    "• Pour les personnes qui ne disposent pas de Mobile Money ou préfèrent le liquide :\n\n" +
                    "• La trésorière clique sur 'Nouveau Versement', sélectionne le choriste, indique la somme reçue et valide.\n\n" +
                    "• Le montant est immédiatement crédité dans la comptabilité officielle.\n\n" +
                    "• Résultat : aucun écart possible entre les espèces en boîte et le journal officiel !");


            // =================================================================
            // SLIDE 7 : GESTION DES DÉCAISSEMENTS & SORTIES DE CAISSE
            // =================================================================
            XSLFSlide slide7 = ppt.createSlide();
            dessinerEnTete(slide7, "6. GESTION DES DÉPENSES & SORTIES DE CAISSE", "Une maîtrise stricte et documentée de chaque franc décaissé");

            dessinerCarte(slide7, 60, 120, 400, 340, "Procédure d'Enregistrement", "Responsabilité & Justification",
                    "1. Choix du compte source :\n" +
                    "   La trésorière précise si la dépense est issue de la Caisse Générale ou du Fonds de Soutien.\n\n" +
                    "2. Saisie des informations clés :\n" +
                    "   - Montant exact décaissé\n" +
                    "   - Motif précis (ex: Achat de partitions, location sono, collation)\n" +
                    "   - Nom du bénéficiaire ou du fournisseur\n" +
                    "   - Référence de la facturette ou du ticket.\n\n" +
                    "3. Traçabilité : Le nom de la trésorière ayant enregistré la sortie est automatiquement consigné.");

            dessinerCarte(slide7, 500, 120, 400, 340, "Impact Immédiat sur les Soldes", "Sécurité Anti-Découvert",
                    "• Le solde de la caisse est instantanément débité à la validation.\n\n" +
                    "• Visualisation immédiate des fonds réellement disponibles.\n\n" +
                    "• Fin des mauvaises surprises en fin de trimestre : chaque achat est connu, consigné et vérifiable.\n\n" +
                    "• Historique complet consultable à tout moment avec recherche par date, motif ou bénéficiaire.");


            // =================================================================
            // SLIDE 8 : LES EXPORTS EXCEL EN 1 CLIC POUR LE BUREAU ET LA PAROISSE
            // =================================================================
            XSLFSlide slide8 = ppt.createSlide();
            dessinerEnTete(slide8, "7. LES RAPPORTS FINANCIERS & EXPORTS EXCEL", "Des documents officiels prêts pour le Père Curé et le Conseil Paroissial");

            dessinerCarte(slide8, 60, 120, 400, 340, "Export Caisse Générale (.xlsx)", "Comptabilité Complète",
                    "• Téléchargement instantané en 1 clic au format standard Excel.\n\n" +
                    "• Contenu du rapport :\n" +
                    "   - Tableau de synthèse des recettes, dépenses et soldes nets\n" +
                    "   - Journal exhaustif des versements par donateur, pupitre et mode de paiement\n" +
                    "   - Journal exhaustif des dépenses avec motifs et justificatifs.\n\n" +
                    "• Prêt à être imprimé ou transmis directement par e-mail.");

            dessinerCarte(slide8, 500, 120, 400, 340, "Export Fonds de Soutien (.xlsx)", "Dédié à la Présidence",
                    "• Téléchargement dédié depuis la carte ou le bas de page.\n\n" +
                    "• Contenu du rapport :\n" +
                    "   - Total cotisé, total décaissé et solde disponible du Fonds\n" +
                    "   - Liste nominative des donateurs avec numéros de téléphone et montants\n" +
                    "   - Liste des actions de soutien menées avec bénéficiaires.\n\n" +
                    "• Idéal pour rendre compte aux anciens Présidents et Bienfaiteurs lors des assemblées.");


            // =================================================================
            // SLIDE 9 : SÉCURITÉ & SÉPARATION DES RÔLES
            // =================================================================
            XSLFSlide slide9 = ppt.createSlide();
            dessinerEnTete(slide9, "8. GOUVERNANCE & SÉPARATION DES RÔLES", "Une protection adaptée pour garantir la discrétion et la sérénité");

            dessinerCarte(slide9, 60, 120, 400, 340, "Rôle Trésorerie", "Gestion Financière Quotidienne",
                    "• Accès sécurisé par identifiant et mot de passe personnel.\n\n" +
                    "• Droits d'action :\n" +
                    "   - Visualiser les soldes consolidés en direct\n" +
                    "   - Enregistrer les encaissements reçus en espèces\n" +
                    "   - Saisir les décaissements et justificatifs\n" +
                    "   - Télécharger les exports Excel officiels.\n\n" +
                    "• Ne peut pas modifier ou supprimer les comptes d'autres trésorières.");

            dessinerCarte(slide9, 500, 120, 400, 340, "Rôle Administrateur (Bureau)", "Supervision & Sécurité",
                    "• Accès réservé au Responsable Informatique et au Président.\n\n" +
                    "• Droits d'action :\n" +
                    "   - Créer de nouveaux comptes de trésorières lors des renouvellements de mandat\n" +
                    "   - Réinitialiser un mot de passe en cas d'oubli d'une trésorière\n" +
                    "   - Désactiver temporairement un accès en cas de congé ou départ\n\n" +
                    "• Assure la pérennité de l'outil à chaque renouvellement de bureau paroissial.");


            // =================================================================
            // SLIDE 10 : LA CLÔTURE DE CAISSE PÉRIODIQUE
            // =================================================================
            XSLFSlide slide10 = ppt.createSlide();
            dessinerEnTete(slide10, "9. LA CLÔTURE PÉRIODIQUE DES COMPTES", "Un rapprochement simple et irréfutable pour une paix durable");

            dessinerCarte(slide10, 60, 120, 400, 340, "Principe du Rapprochement", "Concordance Parfaite",
                    "1. Total théorique :\n" +
                    "   L'application calcule en temps réel : (Total des recettes) - (Total des sorties).\n\n" +
                    "2. Comptage physique :\n" +
                    "   La trésorière fait l'inventaire des espèces en boîte et vérifie le solde affiché sur le compte Wave Pro et le relevé bancaire.\n\n" +
                    "3. Rapprochement instantané :\n" +
                    "   Les deux montants doivent concorder au centime près. Tout écart est immédiatement identifié et régularisé.");

            dessinerCarte(slide10, 500, 120, 400, 340, "Le Procès-Verbal de Caisse", "Confiance avec la Paroisse",
                    "• En fin de trimestre ou avant les assemblées générales, le rapport officiel est cosigné par la Trésorière et le Président.\n\n" +
                    "• Présentation claire et sereine devant le Père Curé :\n" +
                    "   Les comptes de la chorale sont clairs, transparents et audités.\n\n" +
                    "• Climat spirituel préservé : La chorale rayonne dans la louange sans suspicion ni tracas financier.");


            // =================================================================
            // SLIDE 11 : GUIDE D'INSTALLATION SUR SMARTPHONE (PWA)
            // =================================================================
            XSLFSlide slide11 = ppt.createSlide();
            dessinerEnTete(slide11, "10. INSTALLATION FACILE SUR SMARTPHONE (PWA)", "Une application légère sans passer par l'App Store ou le Play Store");

            dessinerCarte(slide11, 60, 120, 400, 340, "Sur Android (Chrome)", "En 2 Clics",
                    "1. Ouvrir le lien officiel dans Google Chrome.\n\n" +
                    "2. Cliquer sur les 3 petits points verticaux en haut à droite du navigateur.\n\n" +
                    "3. Sélectionner 'Ajouter à l'écran d'accueil' ou 'Installer l'application'.\n\n" +
                    "4. L'icône de la Chorale Salve Regina apparaît sur votre écran de téléphone comme une vraie application !");

            dessinerCarte(slide11, 500, 120, 400, 340, "Sur iPhone (Safari)", "En 2 Clics",
                    "1. Ouvrir le lien officiel dans le navigateur Safari.\n\n" +
                    "2. Cliquer sur le bouton de partage au bas de l'écran (carré avec une flèche vers le haut).\n\n" +
                    "3. Faire défiler et choisir 'Sur l'écran d'accueil'.\n\n" +
                    "4. L'icône est créée instantanément, accessible d'un simple toucher de doigt lors de chaque répétition !");


            // =================================================================
            // SLIDE 12 : CONCLUSION & COORDONNÉES
            // =================================================================
            XSLFSlide slide12 = ppt.createSlide();
            dessinerFond(slide12, COLOR_NAVY);

            XSLFTextBox boxFin = slide12.createTextBox();
            boxFin.setAnchor(new Rectangle(60, 60, 840, 420));
            creerParagraphe(boxFin, "CHORALE SALVE REGINA • PAROISSE SAINT-JEAN", COLOR_GOLD, 24, true, false);
            creerParagraphe(boxFin, "« Chanter, c'est prier deux fois — Gérer avec rigueur, c'est servir dans l'Amour »", new Color(203, 213, 225), 14, false, true);

            creerParagraphe(boxFin, "\nRésumé des Liens & Ressources :", COLOR_WHITE, 16, true, false);
            creerParagraphe(boxFin, "• Page d'accueil & Versements en ligne : https://salve-regina-pwa.onrender.com/accueil", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Espace Sécurisé de Trésorerie : https://salve-regina-pwa.onrender.com/connexion", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Formats d'exports supportés : Excel (.xlsx) et Reçus numériques officiels", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Moyens de paiement intégrés : Wave, Orange Money, MTN Mobile Money, Moov Money, Espèces", COLOR_WHITE, 12, false, false);
            creerParagraphe(boxFin, "• Support & Assistance Fraternelle : Équipe de Gestion Salve Regina", COLOR_GOLD, 12, true, false);

            creerParagraphe(boxFin, "\nJubilé des 20 Ans de Grâce (2006 - 2026) • Que Dieu bénisse notre ministère liturgique !", new Color(254, 243, 199), 13, true, false);

            // Écriture du fichier PPTX
            File dossierDocs = new File("c:\\francois\\miracleapp\\salve-regina-pwa\\docs");
            if (!dossierDocs.exists()) dossierDocs.mkdirs();

            File outDoc = new File(dossierDocs, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDoc)) {
                ppt.write(fos);
            }

            File outDocFonctionnel = new File(dossierDocs, "GUIDE_FONCTIONNEL_SALVE_REGINA.pptx");
            try (FileOutputStream fos = new FileOutputStream(outDocFonctionnel)) {
                ppt.write(fos);
            }

            File dossierArtifact = new File("C:\\Users\\franc\\.gemini\\antigravity\\brain\\930556be-c0df-4d5d-a9fc-b9f0b1535740");
            if (dossierArtifact.exists()) {
                File outArt = new File(dossierArtifact, "GUIDE_FONCTIONNEL_SALVE_REGINA.pptx");
                try (FileOutputStream fos = new FileOutputStream(outArt)) {
                    ppt.write(fos);
                }
                File outArt2 = new File(dossierArtifact, "GUIDE_UTILISATEUR_SALVE_REGINA.pptx");
                try (FileOutputStream fos = new FileOutputStream(outArt2)) {
                    ppt.write(fos);
                }
            }

            System.out.println("SUCCES_GENERATION_PPTX_FONCTIONNEL: " + outDocFonctionnel.getAbsolutePath());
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

        // Barre d'accentuation haute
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
