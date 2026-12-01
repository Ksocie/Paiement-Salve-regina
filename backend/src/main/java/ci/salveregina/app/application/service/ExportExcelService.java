package ci.salveregina.app.application.service;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.BilanTresorerieDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.DecaissementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.VersementDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service de génération de classeurs Excel professionnels (.xlsx) pour la Trésorerie Salve Regina.
 */
@Service
public class ExportExcelService {

    private static final Logger log = LoggerFactory.getLogger(ExportExcelService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("UTC"));

    public byte[] genererExportGlobal(
            BilanTresorerieDto bilan,
            List<VersementDto> versements,
            List<DecaissementDto> decaissements
    ) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = creerStyleEnTete(workbook, IndexedColors.DARK_TEAL.getIndex());
            CellStyle headerAmberStyle = creerStyleEnTete(workbook, IndexedColors.DARK_YELLOW.getIndex());
            CellStyle headerRoseStyle = creerStyleEnTete(workbook, IndexedColors.MAROON.getIndex());
            CellStyle numberStyle = creerStyleNombre(workbook);
            CellStyle dateStyle = creerStyleTexteCentre(workbook);
            CellStyle textStyle = creerStyleTexte(workbook);
            CellStyle titleStyle = creerStyleTitre(workbook);

            // =================================================================
            // 1. FEUILLE : BILAN & COMPTES
            // =================================================================
            Sheet sheetBilan = workbook.createSheet("Bilan & Soldes");
            sheetBilan.setDisplayGridlines(true);

            int rowIdx = 0;
            Row rowTitle = sheetBilan.createRow(rowIdx++);
            Cell cellTitle = rowTitle.createCell(0);
            cellTitle.setCellValue("CHORALE SALVE REGINA • BILAN GÉNÉRAL DE TRÉSORERIE");
            cellTitle.setCellStyle(titleStyle);

            rowIdx++; // Ligne vide

            // Tableau Synthèse
            Row rHead = sheetBilan.createRow(rowIdx++);
            String[] colsBilan = {"Compte de Trésorerie", "Total Collecté Brut (FCFA)", "Frais Dépôts (1,5%+100+1%)", "Total Décaissé (FCFA)", "Frais Retraits (1%)", "Solde Net Disponible (FCFA)"};
            for (int i = 0; i < colsBilan.length; i++) {
                Cell c = rHead.createCell(i);
                c.setCellValue(colsBilan[i]);
                c.setCellStyle(headerStyle);
            }

            // Ligne Caisse Générale
            Row rGeneral = sheetBilan.createRow(rowIdx++);
            rGeneral.createCell(0).setCellValue("Caisse Générale (Cotisations & Dons)");
            rGeneral.getCell(0).setCellStyle(textStyle);
            creerCelluleNombre(rGeneral, 1, bilan != null ? bilan.totalCollecteGeneral() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rGeneral, 2, bilan != null ? bilan.totalFraisDepotGeneral() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rGeneral, 3, bilan != null ? bilan.totalDecaisseGeneral() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rGeneral, 4, bilan != null ? bilan.totalFraisRetraitGeneral() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rGeneral, 5, bilan != null ? bilan.soldeGeneral() : BigDecimal.ZERO, numberStyle);

            // Ligne Fonds de Soutien
            Row rFonds = sheetBilan.createRow(rowIdx++);
            rFonds.createCell(0).setCellValue("Fonds de Soutien (Présidence & Anciens)");
            rFonds.getCell(0).setCellStyle(textStyle);
            creerCelluleNombre(rFonds, 1, bilan != null ? bilan.totalCollecteFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rFonds, 2, bilan != null ? bilan.totalFraisDepotFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rFonds, 3, bilan != null ? bilan.totalDecaisseFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rFonds, 4, bilan != null ? bilan.totalFraisRetraitFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rFonds, 5, bilan != null ? bilan.soldeFondsSoutien() : BigDecimal.ZERO, numberStyle);

            for (int i = 0; i < colsBilan.length; i++) {
                sheetBilan.autoSizeColumn(i);
                sheetBilan.setColumnWidth(i, Math.max(sheetBilan.getColumnWidth(i), 5500));
            }

            // =================================================================
            // 2. FEUILLE : VERSEMENTS REÇUS
            // =================================================================
            Sheet sheetVersements = workbook.createSheet("Versements Validés");
            sheetVersements.setDisplayGridlines(true);

            rowIdx = 0;
            Row rVTitle = sheetVersements.createRow(rowIdx++);
            Cell cVTitle = rVTitle.createCell(0);
            cVTitle.setCellValue("HISTORIQUE DES VERSEMENTS VALIDÉS");
            cVTitle.setCellStyle(titleStyle);

            rowIdx++;

            Row rVHead = sheetVersements.createRow(rowIdx++);
            String[] colsV = {"Date & Heure", "Référence", "Nom & Prénom(s)", "Téléphone", "Pupitre", "Rubrique / Motif", "Montant (FCFA)", "Opérateur"};
            for (int i = 0; i < colsV.length; i++) {
                Cell c = rVHead.createCell(i);
                c.setCellValue(colsV[i]);
                c.setCellStyle(headerStyle);
            }

            BigDecimal totalVersements = BigDecimal.ZERO;
            if (versements != null) {
                for (VersementDto v : versements) {
                    Row r = sheetVersements.createRow(rowIdx++);
                    r.createCell(0).setCellValue(v.dateCreation() != null ? DATE_FORMATTER.format(v.dateCreation()) : "");
                    r.getCell(0).setCellStyle(dateStyle);

                    r.createCell(1).setCellValue(v.reference() != null ? v.reference() : "");
                    r.getCell(1).setCellStyle(textStyle);

                    r.createCell(2).setCellValue(v.nomDonateur() != null ? v.nomDonateur() : "");
                    r.getCell(2).setCellStyle(textStyle);

                    r.createCell(3).setCellValue(v.telephone() != null ? v.telephone() : "");
                    r.getCell(3).setCellStyle(textStyle);

                    r.createCell(4).setCellValue(v.pupitreLibelle() != null ? v.pupitreLibelle() : (v.pupitre() != null ? v.pupitre() : ""));
                    r.getCell(4).setCellStyle(textStyle);

                    r.createCell(5).setCellValue(v.motifLibelle() != null ? v.motifLibelle() : (v.motif() != null ? v.motif() : ""));
                    r.getCell(5).setCellStyle(textStyle);

                    BigDecimal montant = v.montant() != null ? v.montant() : BigDecimal.ZERO;
                    totalVersements = totalVersements.add(montant);
                    creerCelluleNombre(r, 6, montant, numberStyle);

                    r.createCell(7).setCellValue(v.operateur() != null ? v.operateur() : "");
                    r.getCell(7).setCellStyle(dateStyle);
                }
            }

            // Ligne Total Versements
            Row rVTotal = sheetVersements.createRow(rowIdx);
            Cell cTotalLabel = rVTotal.createCell(5);
            cTotalLabel.setCellValue("TOTAL ENCAISSÉ :");
            cTotalLabel.setCellStyle(headerAmberStyle);
            creerCelluleNombre(rVTotal, 6, totalVersements, headerAmberStyle);

            for (int i = 0; i < colsV.length; i++) {
                sheetVersements.autoSizeColumn(i);
                sheetVersements.setColumnWidth(i, Math.max(sheetVersements.getColumnWidth(i), 4200));
            }

            // =================================================================
            // 3. FEUILLE : DÉCAISSEMENTS (SORTIES)
            // =================================================================
            Sheet sheetDecaissements = workbook.createSheet("Décaissements");
            sheetDecaissements.setDisplayGridlines(true);

            rowIdx = 0;
            Row rDTitle = sheetDecaissements.createRow(rowIdx++);
            Cell cDTitle = rDTitle.createCell(0);
            cDTitle.setCellValue("HISTORIQUE DES DÉCAISSEMENTS ET SORTIES DE CAISSE");
            cDTitle.setCellStyle(titleStyle);

            rowIdx++;

            Row rDHead = sheetDecaissements.createRow(rowIdx++);
            String[] colsD = {"Date & Heure", "Référence", "Compte Débité", "Motif / Justificatif", "Montant (FCFA)", "Bénéficiaire", "Enregistré Par"};
            for (int i = 0; i < colsD.length; i++) {
                Cell c = rDHead.createCell(i);
                c.setCellValue(colsD[i]);
                c.setCellStyle(headerRoseStyle);
            }

            BigDecimal totalDecaissements = BigDecimal.ZERO;
            if (decaissements != null) {
                for (DecaissementDto d : decaissements) {
                    Row r = sheetDecaissements.createRow(rowIdx++);
                    r.createCell(0).setCellValue(d.dateCreation() != null ? DATE_FORMATTER.format(d.dateCreation()) : "");
                    r.getCell(0).setCellStyle(dateStyle);

                    r.createCell(1).setCellValue(d.reference() != null ? d.reference() : "");
                    r.getCell(1).setCellStyle(textStyle);

                    String compteLibelle = "FONDS_SOUTIEN".equalsIgnoreCase(d.typeFonds()) ? "Fonds de Soutien" : "Caisse Générale";
                    r.createCell(2).setCellValue(compteLibelle);
                    r.getCell(2).setCellStyle(textStyle);

                    r.createCell(3).setCellValue(d.motif() != null ? d.motif() : "");
                    r.getCell(3).setCellStyle(textStyle);

                    BigDecimal montant = d.montant() != null ? d.montant() : BigDecimal.ZERO;
                    totalDecaissements = totalDecaissements.add(montant);
                    creerCelluleNombre(r, 4, montant, numberStyle);

                    r.createCell(5).setCellValue(d.beneficiaire() != null ? d.beneficiaire() : "");
                    r.getCell(5).setCellStyle(textStyle);

                    r.createCell(6).setCellValue(d.auteur() != null ? d.auteur() : "");
                    r.getCell(6).setCellStyle(textStyle);
                }
            }

            // Ligne Total Décaissements
            Row rDTotal = sheetDecaissements.createRow(rowIdx);
            Cell cDTotalLabel = rDTotal.createCell(3);
            cDTotalLabel.setCellValue("TOTAL DÉCAISSÉ :");
            cDTotalLabel.setCellStyle(headerRoseStyle);
            creerCelluleNombre(rDTotal, 4, totalDecaissements, headerRoseStyle);

            for (int i = 0; i < colsD.length; i++) {
                sheetDecaissements.autoSizeColumn(i);
                sheetDecaissements.setColumnWidth(i, Math.max(sheetDecaissements.getColumnWidth(i), 4500));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Erreur lors de la génération Excel globale : ", e);
            throw new RuntimeException("Impossible de générer le fichier Excel de trésorerie", e);
        }
    }

    public byte[] genererExportFondsSoutien(
            BilanTresorerieDto bilan,
            List<VersementDto> contributions,
            List<DecaissementDto> retraits
    ) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerAmberStyle = creerStyleEnTete(workbook, IndexedColors.DARK_YELLOW.getIndex());
            CellStyle headerRoseStyle = creerStyleEnTete(workbook, IndexedColors.MAROON.getIndex());
            CellStyle numberStyle = creerStyleNombre(workbook);
            CellStyle dateStyle = creerStyleTexteCentre(workbook);
            CellStyle textStyle = creerStyleTexte(workbook);
            CellStyle titleStyle = creerStyleTitre(workbook);

            Sheet sheet = workbook.createSheet("Fonds de Soutien");
            sheet.setDisplayGridlines(true);

            int rowIdx = 0;
            Row rTitle = sheet.createRow(rowIdx++);
            Cell cTitle = rTitle.createCell(0);
            cTitle.setCellValue("RAPPORT OFFICIEL DU FONDS DE SOUTIEN • CHORALE SALVE REGINA");
            cTitle.setCellStyle(titleStyle);

            rowIdx++;

            // Synthèse
            Row rSyntheseHead = sheet.createRow(rowIdx++);
            String[] synthCols = {"Total Cotisé (FCFA)", "Total Décaissé (FCFA)", "Solde Restant (FCFA)"};
            for (int i = 0; i < synthCols.length; i++) {
                Cell c = rSyntheseHead.createCell(i);
                c.setCellValue(synthCols[i]);
                c.setCellStyle(headerAmberStyle);
            }

            Row rSyntheseVal = sheet.createRow(rowIdx++);
            creerCelluleNombre(rSyntheseVal, 0, bilan != null ? bilan.totalCollecteFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rSyntheseVal, 1, bilan != null ? bilan.totalDecaisseFondsSoutien() : BigDecimal.ZERO, numberStyle);
            creerCelluleNombre(rSyntheseVal, 2, bilan != null ? bilan.soldeFondsSoutien() : BigDecimal.ZERO, numberStyle);

            rowIdx += 2;

            // SECTION 1: CONTRIBUTIONS REÇUES
            Row rSub1 = sheet.createRow(rowIdx++);
            Cell cSub1 = rSub1.createCell(0);
            cSub1.setCellValue("CONTRIBUTIONS REÇUES (FONDS DE SOUTIEN)");
            cSub1.setCellStyle(titleStyle);

            Row rCHead = sheet.createRow(rowIdx++);
            String[] colsC = {"Date", "Référence", "Donateur", "Téléphone", "Pupitre", "Montant (FCFA)", "Opérateur"};
            for (int i = 0; i < colsC.length; i++) {
                Cell c = rCHead.createCell(i);
                c.setCellValue(colsC[i]);
                c.setCellStyle(headerAmberStyle);
            }

            if (contributions != null) {
                for (VersementDto v : contributions) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(v.dateCreation() != null ? DATE_FORMATTER.format(v.dateCreation()) : "");
                    r.getCell(0).setCellStyle(dateStyle);

                    r.createCell(1).setCellValue(v.reference() != null ? v.reference() : "");
                    r.getCell(1).setCellStyle(dateStyle);

                    r.createCell(2).setCellValue(v.nomDonateur() != null ? v.nomDonateur() : "");
                    r.getCell(2).setCellStyle(textStyle);

                    r.createCell(3).setCellValue(v.telephone() != null ? v.telephone() : "");
                    r.getCell(3).setCellStyle(dateStyle);

                    r.createCell(4).setCellValue(v.pupitreLibelle() != null ? v.pupitreLibelle() : (v.pupitre() != null ? v.pupitre() : ""));
                    r.getCell(4).setCellStyle(textStyle);

                    creerCelluleNombre(r, 5, v.montant() != null ? v.montant() : BigDecimal.ZERO, numberStyle);

                    r.createCell(6).setCellValue(v.operateur() != null ? v.operateur() : "");
                    r.getCell(6).setCellStyle(dateStyle);
                }
            }

            rowIdx += 2;

            // SECTION 2: DÉCAISSEMENTS SUR LE FONDS DE SOUTIEN
            Row rSub2 = sheet.createRow(rowIdx++);
            Cell cSub2 = rSub2.createCell(0);
            cSub2.setCellValue("DÉPENSES & SORTIES SUR LE FONDS DE SOUTIEN");
            cSub2.setCellStyle(titleStyle);

            Row rRHead = sheet.createRow(rowIdx++);
            String[] colsR = {"Date", "Réf. Dépense", "Motif / Justificatif", "Montant (FCFA)", "Bénéficiaire", "Auteur"};
            for (int i = 0; i < colsR.length; i++) {
                Cell c = rRHead.createCell(i);
                c.setCellValue(colsR[i]);
                c.setCellStyle(headerRoseStyle);
            }

            if (retraits != null) {
                for (DecaissementDto d : retraits) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(d.dateCreation() != null ? DATE_FORMATTER.format(d.dateCreation()) : "");
                    r.getCell(0).setCellStyle(dateStyle);

                    r.createCell(1).setCellValue(d.reference() != null ? d.reference() : "");
                    r.getCell(1).setCellStyle(dateStyle);

                    r.createCell(2).setCellValue(d.motif() != null ? d.motif() : "");
                    r.getCell(2).setCellStyle(textStyle);

                    creerCelluleNombre(r, 3, d.montant() != null ? d.montant() : BigDecimal.ZERO, numberStyle);

                    r.createCell(4).setCellValue(d.beneficiaire() != null ? d.beneficiaire() : "");
                    r.getCell(4).setCellStyle(textStyle);

                    r.createCell(5).setCellValue(d.auteur() != null ? d.auteur() : "");
                    r.getCell(5).setCellStyle(textStyle);
                }
            }

            for (int i = 0; i < 7; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 4800));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Erreur lors de la génération Excel Fonds de Soutien : ", e);
            throw new RuntimeException("Impossible de générer le fichier Excel du Fonds de Soutien", e);
        }
    }

    private void creerCelluleNombre(Row row, int col, BigDecimal valeur, CellStyle style) {
        Cell c = row.createCell(col);
        if (valeur != null) {
            c.setCellValue(valeur.doubleValue());
        } else {
            c.setCellValue(0);
        }
        c.setCellStyle(style);
    }

    private CellStyle creerStyleEnTete(Workbook wb, short bgColor) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        style.setFillForegroundColor(bgColor);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle creerStyleNombre(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        DataFormat format = wb.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle creerStyleTexte(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle creerStyleTexteCentre(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle creerStyleTitre(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.DARK_TEAL.getIndex());
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
}
