package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.DecaissementEntity;

import java.math.BigDecimal;
import java.time.Instant;

public record DecaissementDto(
        Long id,
        String reference,
        String typeFonds,
        String typeFondsLibelle,
        BigDecimal montant,
        String motif,
        String beneficiaire,
        String auteur,
        Instant dateCreation,
        String rubrique
) {
    public DecaissementDto(
            Long id,
            String reference,
            String typeFonds,
            String typeFondsLibelle,
            BigDecimal montant,
            String motif,
            String beneficiaire,
            String auteur,
            Instant dateCreation
    ) {
        this(id, reference, typeFonds, typeFondsLibelle, montant, motif, beneficiaire, auteur, dateCreation, null);
    }

    public static DecaissementDto depuisEntity(DecaissementEntity e) {
        String libelle = "Caisse Générale";
        if ("FONDS_SOUTIEN".equalsIgnoreCase(e.getTypeFonds())) {
            libelle = "Fonds de soutien (Présidence & Anciens)";
        }
        return new DecaissementDto(
                e.getId(),
                e.getReference(),
                e.getTypeFonds(),
                libelle,
                e.getMontant(),
                e.getMotif(),
                e.getBeneficiaire(),
                e.getAuteur(),
                e.getDateCreation(),
                e.getRubrique()
        );
    }
}
