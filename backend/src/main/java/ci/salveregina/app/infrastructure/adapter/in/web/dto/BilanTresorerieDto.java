package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;

public record BilanTresorerieDto(
        BigDecimal totalCollecteGeneral,
        BigDecimal totalFraisDepotGeneral,
        BigDecimal totalDecaisseGeneral,
        BigDecimal totalFraisRetraitGeneral,
        BigDecimal soldeGeneral,
        BigDecimal totalCollecteFondsSoutien,
        BigDecimal totalFraisDepotFondsSoutien,
        BigDecimal totalDecaisseFondsSoutien,
        BigDecimal totalFraisRetraitFondsSoutien,
        BigDecimal soldeFondsSoutien
) {}
