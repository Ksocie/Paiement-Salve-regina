package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import java.time.Instant;

public record RubriqueOptionDto(
        Long id,
        String typeRubrique,
        String titre,
        String description,
        Boolean actif,
        Instant dateCreation
) {}
