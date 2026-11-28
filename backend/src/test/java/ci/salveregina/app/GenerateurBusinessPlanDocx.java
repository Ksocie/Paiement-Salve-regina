package ci.salveregina.app;

import org.apache.poi.xwpf.usermodel.*;
import org.junit.jupiter.api.Test;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigInteger;

public class GenerateurBusinessPlanDocx {

    private static final String COLOR_PRIMARY = "1E3A8A";   // Bleu nuit liturgique
    private static final String COLOR_GOLD = "B45309";      // Or / Ambre sacré
    private static final String COLOR_DARK = "1F2937";      // Texte sombre
    private static final String COLOR_MUTED = "4B5563";     // Texte secondaire
    private static final String COLOR_BG_LIGHT = "F3F4F6";  // Fond cellule clair
    private static final String COLOR_BG_HEADER = "1E3A8A"; // Fond en-tête tableau

    @Test
    public void genererDocumentBusinessPlan() throws Exception {
        try (XWPFDocument doc = new XWPFDocument()) {

            // Configuration des marges A4 (2.5 cm partout = 1440 twips)
            CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
            CTPageMar pageMar = sectPr.addNewPgMar();
            pageMar.setLeft(BigInteger.valueOf(1440));
            pageMar.setRight(BigInteger.valueOf(1440));
            pageMar.setTop(BigInteger.valueOf(1440));
            pageMar.setBottom(BigInteger.valueOf(1440));

            // =========================================================================
            // 1. PAGE DE GARDE PROFESSIONNELLE
            // =========================================================================
            ajouterSautDeLigne(doc, 2);

            XWPFParagraph pDevise = doc.createParagraph();
            pDevise.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rDevise = pDevise.createRun();
            rDevise.setText("« QUI BENE CANTAT, BIS ORAT »");
            rDevise.setFontFamily("Georgia");
            rDevise.setFontSize(11);
            rDevise.setItalic(true);
            rDevise.setColor(COLOR_GOLD);
            rDevise.setBold(true);

            ajouterSautDeLigne(doc, 1);

            XWPFParagraph pOrganisme = doc.createParagraph();
            pOrganisme.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rOrg = pOrganisme.createRun();
            rOrg.setText("PAROISSE SAINT-JEAN • ARCHIDIOCÈSE D'ABIDJAN");
            rOrg.setFontFamily("Calibri");
            rOrg.setFontSize(12);
            rOrg.setColor(COLOR_MUTED);
            rOrg.setBold(true);

            ajouterSautDeLigne(doc, 2);

            XWPFParagraph pTitre = doc.createParagraph();
            pTitre.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rTitre = pTitre.createRun();
            rTitre.setText("BUSINESS PLAN STRATÉGIQUE");
            rTitre.setFontFamily("Georgia");
            rTitre.setFontSize(26);
            rTitre.setBold(true);
            rTitre.setColor(COLOR_PRIMARY);

            XWPFParagraph pSousTitre = doc.createParagraph();
            pSousTitre.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rSub = pSousTitre.createRun();
            rSub.setText("Solution Digitale de Collecte de Dons, Cotisations & Gouvernance Financière");
            rSub.setFontFamily("Calibri");
            rSub.setFontSize(15);
            rSub.setColor(COLOR_GOLD);
            rSub.setBold(true);

            ajouterSautDeLigne(doc, 3);

            // Encadré de contexte Jubilé
            XWPFTable cadreJubile = doc.createTable(1, 1);
            cadreJubile.setWidth("100%");
            XWPFTableCell cJubile = cadreJubile.getRow(0).getCell(0);
            setCellBackground(cJubile, "FEF3C7"); // ambre très clair
            setCellMargins(cJubile, 250, 300, 250, 300);

            XWPFParagraph pCadre = cJubile.getParagraphs().get(0);
            pCadre.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rCadreTitre = pCadre.createRun();
            rCadreTitre.setText("CÉLÉBRATION DU GRAND JUBILÉ — 20 ANS DE GRÂCE (2006 - 2026)\n");
            rCadreTitre.setBold(true);
            rCadreTitre.setFontSize(11);
            rCadreTitre.setFontFamily("Calibri");
            rCadreTitre.setColor(COLOR_GOLD);

            XWPFRun rCadreTexte = pCadre.createRun();
            rCadreTexte.setText("Modernisation, inclusion financière Mobile Money et transparence comptable certifiée pour la Chorale Salve Regina.");
            rCadreTexte.setFontSize(10);
            rCadreTexte.setFontFamily("Calibri");
            rCadreTexte.setColor(COLOR_DARK);

            ajouterSautDeLigne(doc, 5);

            // Métadonnées bas de page de garde
            XWPFParagraph pMeta = doc.createParagraph();
            pMeta.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun rMeta = pMeta.createRun();
            rMeta.setText("Porteur du Projet : Bureau Exécutif & Trésorerie Salve Regina\nDate de publication : Novembre 2026 • Version 2.0 Production\nTechnologie : PWA Mobile-First • Spring Boot & Mobile Money");
            rMeta.setFontFamily("Calibri");
            rMeta.setFontSize(10);
            rMeta.setColor(COLOR_MUTED);

            // Saut de page après la couverture
            doc.createParagraph().setPageBreak(true);

            // =========================================================================
            // 2. SOMMAIRE DU DOCUMENT
            // =========================================================================
            creerTitreSection(doc, "SOMMAIRE EXÉCUTIF");
            ajouterParagraphe(doc, "1. Executive Summary & Synthèse du Projet", true);
            ajouterParagraphe(doc, "2. Présentation de la Chorale Salve Regina & Contexte des 20 Ans", true);
            ajouterParagraphe(doc, "3. Problématique du Financement Liturgique & Analyse Comparative", true);
            ajouterParagraphe(doc, "4. La Solution Digitale : Progressive Web App (PWA) Mobile-First", true);
            ajouterParagraphe(doc, "5. Architecture Technique & Sécurité des Données (Spring Security, JWT, BCrypt)", true);
            ajouterParagraphe(doc, "6. Modèle Économique & Stratégie de Pérennisation", true);
            ajouterParagraphe(doc, "7. Plan Financier & Projections de Collecte sur 3 Ans", true);
            ajouterParagraphe(doc, "8. Analyse des Risques & Plan de Continuité Opérationnelle", true);
            ajouterParagraphe(doc, "9. Modalités de Gouvernance & Rôles Organisationnels", true);
            ajouterParagraphe(doc, "10. Conclusion & Validation du Bureau", true);

            ajouterSeparateur(doc);

            // =========================================================================
            // SECTION 1 : EXECUTIVE SUMMARY
            // =========================================================================
            creerTitreSection(doc, "1. EXECUTIVE SUMMARY (RÉSUMÉ EXÉCUTIF)");

            ajouterSousTitre(doc, "1.1 Vision & Ambition");
            ajouterTexte(doc, "Faire de la Chorale Salve Regina une institution de référence en Côte d'Ivoire dans la gestion financière liturgique, alliant piété, excellence musicale et intégrité comptable. L'objectif est d'assurer une totale autonomie budgétaire pour le Jubilé des 20 Ans et les décennies futures, grâce à la numérisation intégrale des cotisations, dons d'offrandes et aides fraternelles.");

            ajouterSousTitre(doc, "1.2 Le Constat & L'Opportunité");
            ajouterTexte(doc, "Dans le modèle historique, plus de 90% des ressources étaient perçues sous forme de pièces et billets. Ce mode de fonctionnement entraînait des pertes de dons (fidèles sans liquidités lors des messes), l'exclusion de la diaspora et des bienfaiteurs distants, ainsi qu'une lourde charge manuelle de suivi pour les trésorières.");

            ajouterSousTitre(doc, "1.3 La Solution Déployée");
            ajouterTexte(doc, "Une application Web Progressive (PWA) mobile-first, directement accessible via QR Code ou lien internet sans barrière de téléchargement sur les stores. Elle permet un paiement instantané par Mobile Money (Wave, Orange Money, MTN, Moov), génère un reçu officiel numérique certifié et met à la disposition du Bureau un back-office étanche avec gestion des décaissements et exports comptables Excel (.xlsx).");

            // =========================================================================
            // SECTION 2 : PRÉSENTATION DE L'ORGANISATION
            // =========================================================================
            creerTitreSection(doc, "2. PRÉSENTATION DE L'ORGANISATION & CONTEXTE");
            ajouterTexte(doc, "Fondée à la Paroisse Saint-Jean d'Abidjan, la Chorale Salve Regina rassemble plus de 80 choristes actifs au service de l'animation liturgique solennelle et des grands temps de la vie paroissiale.");

            ajouterSousTitre(doc, "2.1 Typologie des Acteurs & Pupitres");
            String[] headersPupitres = {"Pupitre / Segment", "Rôle Liturgique", "Contribution au Projet"};
            String[][] dataPupitres = {
                    {"Soprano", "Chants aigus, mélodies principales", "Cotisations régulières & mobilisation famille"},
                    {"Alto", "Harmonisation vocale intermédiaire", "Relais d'onboarding paroissial"},
                    {"Ténor", "Polyphonie masculine aiguë", "Coordination technique et logistique"},
                    {"Basse", "Assise harmonique et profondeur", "Appui aux actions sociales et mécénat"},
                    {"Direction (Maestro)", "Direction musicale et liturgie", "Définition des besoins partitions & équipement"},
                    {"Fidèles & Bienfaiteurs", "Soutien et assemblée paroissiale", "Donateurs réguliers et donateurs d'honneur"}
            };
            creerTableauStylise(doc, headersPupitres, dataPupitres);

            // =========================================================================
            // SECTION 3 : ANALYSE DU MARCHÉ & COMPARATIF
            // =========================================================================
            creerTitreSection(doc, "3. ANALYSE DU MARCHÉ & ÉTAT DES PRATIQUES");
            ajouterTexte(doc, "La digitalisation des quêtes et dons religieux en Afrique de l'Ouest connaît une croissance majeure portée par le taux de pénétration record du Mobile Money (plus de 85% des adultes équipés en Côte d'Ivoire).");

            String[] headersComp = {"Critères", "Quêtes & Cash traditionnel", "Virement bancaire classique", "Solution Salve Regina PWA"};
            String[][] dataComp = {
                    {"Délai de réalisation", "Immédiat mais limité au liquide", "24h à 72h (fastidieux)", "Instantané en 20 secondes"},
                    {"Accessibilité Diaspora", "Impossible sans mandataire", "Frais élevés et formalités", "Totale via simple lien URL"},
                    {"Reçu / Justificatif", "Inexistant ou carnet papier", "Relevé bancaire impersonnel", "Reçu officiel numérique scellé"},
                    {"Erreurs de caisse", "Fréquentes (pertes, écarts)", "Faibles mais rigides", "Zéro écart (validation serveur)"},
                    {"Traçabilité Trésorerie", "Cahier manuscrit hebdomadaire", "Extraction bancaire mensuelle", "Bilan & Export Excel en 1 clic"}
            };
            creerTableauStylise(doc, headersComp, dataComp);

            // =========================================================================
            // SECTION 4 : MODÈLE ÉCONOMIQUE & IMPACT
            // =========================================================================
            creerTitreSection(doc, "4. MODÈLE ÉCONOMIQUE & CRÉATION DE VALEUR");

            ajouterSousTitre(doc, "4.1 Modèle Interne (Paroisse & Chorale)");
            ajouterPuce(doc, "Augmentation estimée de +40% à +65% des collectes de dons lors des messes solennelles et concerts grâce à la suppression de la barrière du liquide.");
            ajouterPuce(doc, "Discipline financière accrue sur les cotisations mensuelles avec suivi clair par pupitre.");
            ajouterPuce(doc, "Gain de 15 à 20 heures par mois pour l'équipe de trésorerie sur la saisie manuelle et les contrôles de caisse.");
            ajouterPuce(doc, "Ségrégation stricte des budgets : le Solde Général (fonctionnement) et le Fonds de Soutien (entraide sociale) sont totalement étanches.");

            ajouterSousTitre(doc, "4.2 Potentiel de Déploiement B2B / Paroissial (Modèle SaaS)");
            ajouterTexte(doc, "L'architecture technique est conçue pour être dupliquée auprès d'autres chorales ou communautés du diocèse sous la forme d'un service d'abonnement clé en main (15 000 à 35 000 FCFA/mois) ou commissionné (1.0% sur les collectes exceptionnelles), générant une rente de maintenance et de développement continu.");

            // =========================================================================
            // SECTION 5 : SÉCURITÉ & ARCHITECTURE TECHNIQUE
            // =========================================================================
            creerTitreSection(doc, "5. ARCHITECTURE TECHNIQUE & SÉCURITÉ DES DONNÉES");
            ajouterTexte(doc, "Le système adopte les standards bancaires et web les plus stricts afin de garantir l'intégrité absolue des transactions.");

            String[] headersTech = {"Composant", "Technologie Retenue", "Bénéfice Stratégique"};
            String[][] dataTech = {
                    {"Interface Utilisateur", "Angular 19 (PWA Standalone)", "Mobile-first, pas de téléchargement store, rapide"},
                    {"Cœur Métier API", "Spring Boot 4 / Java 21 LTS", "Robustesse, typage strict, architecture hexagonale"},
                    {"Contrôle d'Accès", "Spring Security 6 + JWT", "Authentification sans état, protection des API sensibles"},
                    {"Sécurité Mots de Passe", "BCrypt (Salage cryptographique)", "Protection infalsifiable contre le vol d'identifiants"},
                    {"Base de Données", "PostgreSQL Cloud Managée", "Conformité ACID, sauvegardes régulières"},
                    {"Reporting & Audit", "Apache POI 5.3 (Excel .xlsx)", "Génération de bilans multipages auditables"},
                    {"Paiement Mobile", "GeniusPay (Wave, Orange, MTN)", "Multi-opérateurs intégré, webhooks temps réel"}
            };
            creerTableauStylise(doc, headersTech, dataTech);

            // =========================================================================
            // SECTION 6 : PLAN FINANCIER & PROJECTIONS
            // =========================================================================
            creerTitreSection(doc, "6. PLAN FINANCIER & PRÉVISIONS BUDGÉTAIRES (3 ANS)");

            ajouterSousTitre(doc, "6.1 Structure des Charges Fixes Annuelles (OPEX)");
            String[] headersOpex = {"Poste de Dépense", "Périodicité", "Coût Unitaire", "Total Annuel (FCFA)"};
            String[][] dataOpex = {
                    {"Hébergement Application & API (Render)", "Mensuel", "4 500 FCFA", "54 000 FCFA"},
                    {"Base de Données Managée (Render)", "Mensuel", "4 500 FCFA", "54 000 FCFA"},
                    {"Nom de domaine officiel sécurisé (.ci / .org)", "Annuel", "15 000 FCFA", "15 000 FCFA"},
                    {"Supports physiques QR Code (Kakemonos, badges)", "Ponctuel", "50 000 FCFA", "50 000 FCFA"},
                    {"TOTAL OPEX ANNUEL", "-", "-", "173 000 FCFA"}
            };
            creerTableauStylise(doc, headersOpex, dataOpex);

            ajouterSousTitre(doc, "6.2 Projections de Collectes Financières (Hypothèse Prudente)");
            String[] headersRecettes = {"Source de Collecte", "Volume de Contributeurs", "Montant Moyen", "Prévision Annuelle"};
            String[][] dataRecettes = {
                    {"Cotisations ordinaires choristes", "80 choristes × 12 mois", "2 500 FCFA / mois", "2 400 000 FCFA"},
                    {"Fonds de soutien fraternel", "80 choristes × 12 mois", "1 000 FCFA / mois", "960 000 FCFA"},
                    {"Dons libres des messes du dimanche", "25 dons / semaine × 52", "2 000 FCFA / don", "2 600 000 FCFA"},
                    {"Collecte d'honneur Concert Jubilé 20 Ans", "Événement spécial 2026", "Variable", "2 500 000 FCFA"},
                    {"Bienfaiteurs d'honneur & Diaspora", "20 donateurs majeurs", "50 000 FCFA / an", "1 000 000 FCFA"},
                    {"TOTAL REVENUS BRUTS PROJETÉS", "-", "-", "9 460 000 FCFA"}
            };
            creerTableauStylise(doc, headersRecettes, dataRecettes);

            ajouterSousTitre(doc, "6.3 Synthèse du Compte de Résultat d'Exploitation");
            XWPFTable tableSynthese = doc.createTable(4, 2);
            tableSynthese.setWidth("100%");
            remplirLigneSynthese(tableSynthese.getRow(0), "Total des flux collectés bruts", "9 460 000 FCFA", true);
            remplirLigneSynthese(tableSynthese.getRow(1), "Frais de transaction Mobile Money (estimés à 1.8%)", "- 170 280 FCFA", false);
            remplirLigneSynthese(tableSynthese.getRow(2), "Coûts opérationnels serveurs & nom de domaine (OPEX)", "- 173 000 FCFA", false);
            remplirLigneSynthese(tableSynthese.getRow(3), "RÉSULTAT NET DISPONIBLE POUR LES ŒUVRES & LE JUBILÉ", "9 116 720 FCFA", true);

            // =========================================================================
            // SECTION 7 : MATRICE DES RISQUES
            // =========================================================================
            creerTitreSection(doc, "7. ANALYSE DES RISQUES & STRATÉGIE D'ATTÉNUATION");

            String[] headersRisques = {"Risque Identifié", "Niveau", "Plan d'Action Préventif & Curatif"};
            String[][] dataRisques = {
                    {"Réticence au digital des fidèles aînés", "Moyen", "Assistance par de jeunes choristes aux sorties de messe ; maintien de l'option espèces si nécessaire."},
                    {"Panne temporaire d'un réseau Mobile Money", "Faible", "Passerelle multi-réseaux (Wave, Orange, MTN, Moov) permettant un basculement instantané."},
                    {"Sécurité des comptes trésorières", "Élevé", "Ségrégation des rôles Admin/Trésorière, mots de passe BCrypt et révocation de session en 1 clic."},
                    {"Absence de réseau dans la nef de l'église", "Moyen", "Mise en cache PWA des QR Codes et des coordonnées de paiement pour scan en différé."}
            };
            creerTableauStylise(doc, headersRisques, dataRisques);

            // =========================================================================
            // SECTION 8 : GOUVERNANCE & SIGNATURES
            // =========================================================================
            creerTitreSection(doc, "8. MODALITÉS DE GOUVERNANCE & VALIDATION DU BUREAU");
            ajouterTexte(doc, "La mise en œuvre et le suivi des fonds collectés via l'application sont placés sous la responsabilité conjointe du Bureau de la Chorale Salve Regina et du Conseil Pastoral Paroissial.");

            ajouterSautDeLigne(doc, 2);

            XWPFTable tableSignatures = doc.createTable(1, 2);
            tableSignatures.setWidth("100%");

            XWPFTableCell cPres = tableSignatures.getRow(0).getCell(0);
            XWPFParagraph pPres = cPres.getParagraphs().get(0);
            pPres.createRun().setText("Pour le Bureau Exécutif :\n\n\n\n___________________________\nLe / La Président(e) de la Chorale");

            XWPFTableCell cTreso = tableSignatures.getRow(0).getCell(1);
            XWPFParagraph pTreso = cTreso.getParagraphs().get(0);
            pTreso.createRun().setText("Pour la Trésorerie & les Finances :\n\n\n\n___________________________\nLa Trésorière Principale");

            // Écriture du fichier sur le disque
            File dossierDocs = new File("c:\\francois\\miracleapp\\salve-regina-pwa\\docs");
            if (!dossierDocs.exists()) {
                dossierDocs.mkdirs();
            }

            File fichierSortie = new File(dossierDocs, "BUSINESS_PLAN_SALVE_REGINA.docx");
            try (FileOutputStream out = new FileOutputStream(fichierSortie)) {
                doc.write(out);
            }

            // Copie dans le dossier artifact
            File dossierArtifact = new File("C:\\Users\\franc\\.gemini\\antigravity\\brain\\930556be-c0df-4d5d-a9fc-b9f0b1535740");
            if (dossierArtifact.exists()) {
                File fichierArtifact = new File(dossierArtifact, "BUSINESS_PLAN_SALVE_REGINA.docx");
                try (FileOutputStream outArt = new FileOutputStream(fichierArtifact)) {
                    doc.write(outArt);
                }
            }

            System.out.println("SUCCES_GENERATION_DOCX: " + fichierSortie.getAbsolutePath());
        }
    }

    // =========================================================================
    // MÉTHODES UTILITAIRES DE MISE EN PAGE APACHE POI
    // =========================================================================

    private void creerTitreSection(XWPFDocument doc, String titre) {
        ajouterSautDeLigne(doc, 1);
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(300);
        p.setSpacingAfter(150);
        XWPFRun r = p.createRun();
        r.setText(titre);
        r.setFontFamily("Georgia");
        r.setFontSize(15);
        r.setBold(true);
        r.setColor(COLOR_PRIMARY);

        // Ligne de soulignement subtile
        p.setBorderBottom(Borders.SINGLE);
    }

    private void ajouterSousTitre(XWPFDocument doc, String sousTitre) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(200);
        p.setSpacingAfter(100);
        XWPFRun r = p.createRun();
        r.setText(sousTitre);
        r.setFontFamily("Calibri");
        r.setFontSize(12);
        r.setBold(true);
        r.setColor(COLOR_GOLD);
    }

    private void ajouterTexte(XWPFDocument doc, String texte) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(120);
        p.setAlignment(ParagraphAlignment.BOTH);
        XWPFRun r = p.createRun();
        r.setText(texte);
        r.setFontFamily("Calibri");
        r.setFontSize(10.5);
        r.setColor(COLOR_DARK);
    }

    private void ajouterParagraphe(XWPFDocument doc, String texte, boolean gras) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        XWPFRun r = p.createRun();
        r.setText(texte);
        r.setFontFamily("Calibri");
        r.setFontSize(10.5);
        r.setBold(gras);
        r.setColor(COLOR_DARK);
    }

    private void ajouterPuce(XWPFDocument doc, String texte) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        p.setIndentationLeft(360);
        XWPFRun rPuce = p.createRun();
        rPuce.setText("•  ");
        rPuce.setBold(true);
        rPuce.setColor(COLOR_GOLD);

        XWPFRun r = p.createRun();
        r.setText(texte);
        r.setFontFamily("Calibri");
        r.setFontSize(10);
        r.setColor(COLOR_DARK);
    }

    private void ajouterSautDeLigne(XWPFDocument doc, int count) {
        for (int i = 0; i < count; i++) {
            doc.createParagraph().setSpacingAfter(100);
        }
    }

    private void ajouterSeparateur(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(150);
        p.setSpacingAfter(150);
        p.setBorderBottom(Borders.DASHED);
    }

    private void creerTableauStylise(XWPFDocument doc, String[] headers, String[][] data) {
        XWPFTable table = doc.createTable(data.length + 1, headers.length);
        table.setWidth("100%");

        // Ligne d'en-tête
        XWPFTableRow headerRow = table.getRow(0);
        headerRow.setRepeatHeader(true);
        for (int c = 0; c < headers.length; c++) {
            XWPFTableCell cell = headerRow.getCell(c);
            setCellBackground(cell, COLOR_BG_HEADER);
            setCellMargins(cell, 140, 160, 140, 160);
            XWPFParagraph p = cell.getParagraphs().get(0);
            p.setAlignment(ParagraphAlignment.LEFT);
            XWPFRun r = p.createRun();
            r.setText(headers[c]);
            r.setBold(true);
            r.setFontFamily("Calibri");
            r.setFontSize(10);
            r.setColor("FFFFFF");
        }

        // Lignes de données
        for (int i = 0; i < data.length; i++) {
            XWPFTableRow row = table.getRow(i + 1);
            String bgColor = (i % 2 == 1) ? COLOR_BG_LIGHT : "FFFFFF";
            for (int c = 0; c < data[i].length; c++) {
                XWPFTableCell cell = row.getCell(c);
                setCellBackground(cell, bgColor);
                setCellMargins(cell, 120, 140, 120, 140);
                XWPFParagraph p = cell.getParagraphs().get(0);
                p.setAlignment(ParagraphAlignment.LEFT);
                XWPFRun r = p.createRun();
                r.setText(data[i][c]);
                r.setFontFamily("Calibri");
                r.setFontSize(9.5);
                r.setColor(COLOR_DARK);
                if (c == 0) {
                    r.setBold(true);
                }
            }
        }

        ajouterSautDeLigne(doc, 1);
    }

    private void remplirLigneSynthese(XWPFTableRow row, String libelle, String valeur, boolean gras) {
        XWPFTableCell cLibelle = row.getCell(0);
        setCellMargins(cLibelle, 120, 140, 120, 140);
        XWPFParagraph p1 = cLibelle.getParagraphs().get(0);
        XWPFRun r1 = p1.createRun();
        r1.setText(libelle);
        r1.setFontFamily("Calibri");
        r1.setFontSize(gras ? 10.5 : 10);
        r1.setBold(gras);
        r1.setColor(COLOR_DARK);

        XWPFTableCell cValeur = row.getCell(1);
        setCellMargins(cValeur, 120, 140, 120, 140);
        XWPFParagraph p2 = cValeur.getParagraphs().get(0);
        p2.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun r2 = p2.createRun();
        r2.setText(valeur);
        r2.setFontFamily("Calibri");
        r2.setFontSize(gras ? 11 : 10);
        r2.setBold(gras);
        r2.setColor(gras ? COLOR_PRIMARY : COLOR_DARK);

        if (gras) {
            setCellBackground(cLibelle, "E0E7FF");
            setCellBackground(cValeur, "E0E7FF");
        }
    }

    private void setCellBackground(XWPFTableCell cell, String hexColor) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTShd shd = tcPr.isSetShd() ? tcPr.getShd() : tcPr.addNewShd();
        shd.setVal(STShd.CLEAR);
        shd.setColor("auto");
        shd.setFill(hexColor);
    }

    private void setCellMargins(XWPFTableCell cell, int top, int right, int bottom, int left) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTTcMar tcMar = tcPr.isSetTcMar() ? tcPr.getTcMar() : tcPr.addNewTcMar();
        tcMar.addNewTop().setW(BigInteger.valueOf(top));
        tcMar.addNewRight().setW(BigInteger.valueOf(right));
        tcMar.addNewBottom().setW(BigInteger.valueOf(bottom));
        tcMar.addNewLeft().setW(BigInteger.valueOf(left));
    }
}
