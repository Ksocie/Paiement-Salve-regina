package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerRubriqueOptionDto(
        @NotBlank(message = "Le type de rubrique est obligatoire")
        String typeRubrique,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description
) {}
