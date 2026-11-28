package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ConnexionDto(
        @NotBlank(message = "L'identifiant est obligatoire")
        String identifiant,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse
) {}
