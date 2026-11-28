package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerCompteDto(
        @NotBlank(message = "L'identifiant est obligatoire")
        @Size(min = 3, max = 80, message = "L'identifiant doit comporter entre 3 et 80 caractères")
        String identifiant,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 120, message = "Le nom doit comporter entre 2 et 120 caractères")
        String nom,

        String telephone,

        @NotBlank(message = "Le mot de passe initial est obligatoire")
        @Size(min = 4, message = "Le mot de passe doit comporter au moins 4 caractères")
        String motDePasse,

        String role // Optionnel, par défaut "ROLE_TRESORERIE"
) {}
