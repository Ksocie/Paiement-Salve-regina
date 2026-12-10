package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreerDecaissementDto(
        @NotBlank(message = "Le type de fonds est obligatoire")
        String typeFonds,

        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "100.0", message = "Le montant minimum est de 100 FCFA")
        BigDecimal montant,

        @NotBlank(message = "Le motif du décaissement est obligatoire")
        String motif,

        String beneficiaire,
        String auteur,
        String rubrique
) {
    public CreerDecaissementDto(String typeFonds, BigDecimal montant, String motif, String beneficiaire, String auteur) {
        this(typeFonds, montant, motif, beneficiaire, auteur, null);
    }
}
