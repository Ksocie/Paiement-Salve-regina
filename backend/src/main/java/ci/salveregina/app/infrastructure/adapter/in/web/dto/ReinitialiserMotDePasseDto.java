package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReinitialiserMotDePasseDto(
        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 4, message = "Le mot de passe doit comporter au moins 4 caractères")
        String nouveauMotDePasse
) {}
