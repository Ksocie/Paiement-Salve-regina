package ci.salveregina.app;

import ci.salveregina.app.application.service.ExportExcelService;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.BilanTresorerieDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.DecaissementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.VersementDto;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExportExcelServiceTest {

    private final ExportExcelService exportExcelService = new ExportExcelService();

    @Test
    @DisplayName("Doit générer le fichier Excel du Fonds de Soutien avec les colonnes et totaux enrichis")
    void doitGenererFichierExcelFondsSoutien() throws IOException {
        BilanTresorerieDto bilan = new BilanTresorerieDto(
                new BigDecimal("1000000"),
                new BigDecimal("25200"),
                new BigDecimal("200000"),
                new BigDecimal("2000"),
                new BigDecimal("772800"),
                new BigDecimal("500000"),
                new BigDecimal("12700"),
                new BigDecimal("150000"),
                new BigDecimal("1500"),
                new BigDecimal("350000")
        );

        List<VersementDto> contributions = List.of(
                new VersementDto(
                        1L,
                        "SR-2026-1001",
                        "Kouassi Yao Marc",
                        "+22507000001",
                        "marc@example.com",
                        "TENOR",
                        "Ténor",
                        "Fonds de soutien",
                        "Fonds de soutien",
                        "FONDS_SOUTIEN",
                        "Fonds de soutien",
                        2026,
                        "Fonds de soutien",
                        new BigDecimal("250000"),
                        "WAVE",
                        "Wave",
                        "VALIDE",
                        "Validé",
                        "GW-123",
                        null,
                        Instant.now(),
                        Instant.now(),
                        "Don de soutien"
                ),
                new VersementDto(
                        2L,
                        "SR-2026-1002",
                        "Mlle Touré Estelle",
                        "+22505000002",
                        null,
                        "SOPRANO",
                        "Soprano",
                        "Fonds de soutien",
                        "Fonds de soutien",
                        "FONDS_SOUTIEN",
                        "Fonds de soutien",
                        2026,
                        "Fonds de soutien",
                        new BigDecimal("250000"),
                        "ORANGE_MONEY",
                        "Orange Money",
                        "VALIDE",
                        "Validé",
                        "GW-124",
                        null,
                        Instant.now(),
                        Instant.now(),
                        "Contribution bienfaiteur"
                )
        );

        List<DecaissementDto> retraits = List.of(
                new DecaissementDto(
                        10L,
                        "DEC-2026-0001",
                        "FONDS_SOUTIEN",
                        "Fonds de soutien (Présidence & Anciens)",
                        new BigDecimal("150000"),
                        "Aide exceptionnelle fraternelle",
                        "Choriste en difficulté",
                        "Président Salve Regina",
                        Instant.now()
                )
        );

        byte[] fichierBytes = exportExcelService.genererExportFondsSoutien(bilan, contributions, retraits);

        assertThat(fichierBytes).isNotNull();
        assertThat(fichierBytes.length).isGreaterThan(1000);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(fichierBytes))) {
            Sheet sheet = wb.getSheet("Fonds de Soutien");
            assertThat(sheet).isNotNull();

            // Titre en ligne 0
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue())
                    .contains("RAPPORT OFFICIEL DU FONDS DE SOUTIEN");

            // Synthèse : Solde en ligne 3, col 2
            assertThat(sheet.getRow(3).getCell(2).getNumericCellValue()).isEqualTo(350000.0);
        }
    }
}
