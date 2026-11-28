package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;

public record BilanTresorerieDto(
        BigDecimal totalCollecteGeneral,
        BigDecimal totalDecaisseGeneral,
        BigDecimal soldeGeneral,
        BigDecimal totalCollecteFondsSoutien,
        BigDecimal totalDecaisseFondsSoutien,
        BigDecimal soldeFondsSoutien
) {}
