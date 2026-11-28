package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import ci.salveregina.app.domain.model.Versement;

import java.math.BigDecimal;
import java.time.Instant;

public record VersementDto(
        Long id,
        String reference,
        String nomDonateur,
        String telephone,
        String email,
        String pupitre,
        String pupitreLibelle,
        String motif,
        String motifLibelle,
        String rubrique,
        String rubriqueLibelle,
        Integer annee,
        String campagne,
        BigDecimal montant,
        String operateur,
        String operateurLibelle,
        String statut,
        String statutLibelle,
        String referencePasserelle,
        String urlPaiement,
        Instant dateCreation,
        Instant dateValidation,
        String commentaire
) {
    public static VersementDto depuisDomaine(Versement dom) {
        String libelleRubrique = dom.getMotif().getLibelle();
        String motifAffiche = (dom.getCampagne() != null && !dom.getCampagne().isBlank())
                ? dom.getCampagne()
                : libelleRubrique;

        return new VersementDto(
                dom.getId(),
                dom.getReference(),
                dom.getNomDonateur(),
                dom.getTelephone(),
                dom.getEmail(),
                dom.getPupitre().name(),
                dom.getPupitre().getLibelle(),
                motifAffiche,
                motifAffiche,
                dom.getMotif().name(),
                libelleRubrique,
                dom.getAnnee() != null ? dom.getAnnee() : 2026,
                dom.getCampagne(),
                dom.getMontant(),
                dom.getOperateur().name(),
                dom.getOperateur().getNomAffiche(),
                dom.getStatut().name(),
                dom.getStatut().getLibelle(),
                dom.getReferencePasserelle(),
                dom.getUrlPaiement(),
                dom.getDateCreation(),
                dom.getDateValidation(),
                dom.getCommentaire()
        );
    }
}
