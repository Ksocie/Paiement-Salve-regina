package ci.salveregina.app.application.service;

import ci.salveregina.app.domain.exception.MetierException;
import ci.salveregina.app.domain.model.MotifVersement;
import ci.salveregina.app.domain.model.StatutVersement;
import ci.salveregina.app.domain.port.out.VersementPersistencePort;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.BilanTresorerieDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerDecaissementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.DecaissementDto;
import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.DecaissementEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.DecaissementJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.Year;
import java.util.List;

@Service
@Transactional
public class DecaissementService {

    private final DecaissementJpaRepository decaissementRepo;
    private final VersementPersistencePort versementPersistencePort;
    private final SecureRandom random = new SecureRandom();

    public DecaissementService(DecaissementJpaRepository decaissementRepo, VersementPersistencePort versementPersistencePort) {
        this.decaissementRepo = decaissementRepo;
        this.versementPersistencePort = versementPersistencePort;
    }

    public List<DecaissementDto> listerDecaissements(String typeFonds) {
        if (typeFonds != null && !typeFonds.isBlank() && !"TOUS".equalsIgnoreCase(typeFonds)) {
            return decaissementRepo.findByTypeFondsOrderByDateCreationDesc(typeFonds.trim())
                    .stream()
                    .map(DecaissementDto::depuisEntity)
                    .toList();
        }
        return decaissementRepo.findAllByOrderByDateCreationDesc()
                .stream()
                .map(DecaissementDto::depuisEntity)
                .toList();
    }

    public DecaissementDto enregistrerDecaissement(CreerDecaissementDto dto) {
        if (dto.montant() == null || dto.montant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new MetierException("Le montant du décaissement doit être strictement positif.");
        }

        String typeFonds = dto.typeFonds() != null ? dto.typeFonds().trim().toUpperCase() : "GENERAL";
        BigDecimal totalDebit = dto.montant().add(calculerFraisRetrait(dto.montant()));
        BilanTresorerieDto bilan = calculerBilan();

        if ("FONDS_SOUTIEN".equals(typeFonds)) {
            if (totalDebit.compareTo(bilan.soldeFondsSoutien()) > 0) {
                throw new MetierException("Retrait bloqué : solde insuffisant sur le Fonds de Soutien (disponible : "
                        + bilan.soldeFondsSoutien() + " FCFA, requis avec frais 1% : " + totalDebit + " FCFA).");
            }
        } else {
            if (totalDebit.compareTo(bilan.soldeGeneral()) > 0) {
                throw new MetierException("Retrait bloqué : solde insuffisant sur la Caisse Générale (disponible : "
                        + bilan.soldeGeneral() + " FCFA, requis avec frais 1% : " + totalDebit + " FCFA).");
            }
        }

        String ref = "DEC-" + Year.now().getValue() + "-" + (100000 + random.nextInt(900000));
        DecaissementEntity entity = DecaissementEntity.builder()
                .reference(ref)
                .typeFonds(typeFonds)
                .montant(dto.montant())
                .motif(dto.motif())
                .rubrique(dto.rubrique())
                .beneficiaire(dto.beneficiaire())
                .auteur(dto.auteur())
                .dateCreation(Instant.now())
                .build();
        return DecaissementDto.depuisEntity(decaissementRepo.save(entity));
    }

    public void supprimerDecaissement(Long id) {
        decaissementRepo.deleteById(id);
    }

    private static final BigDecimal TAUX_FRAIS_DEPOT = new BigDecimal("0.025"); // 1,5% + 1%
    private static final BigDecimal FRAIS_FIXE_DEPOT = new BigDecimal("100");
    private static final BigDecimal TAUX_FRAIS_RETRAIT = new BigDecimal("0.01"); // 1%

    public BigDecimal calculerFraisDepot(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal frais = montant.multiply(TAUX_FRAIS_DEPOT)
                .add(FRAIS_FIXE_DEPOT)
                .setScale(2, RoundingMode.HALF_UP);
        return frais.min(montant);
    }

    public BigDecimal calculerFraisRetrait(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return montant.multiply(TAUX_FRAIS_RETRAIT).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public BilanTresorerieDto calculerBilan() {
        var tousVersementsValides = versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null);

        BigDecimal totalCollecteGeneral = BigDecimal.ZERO;
        BigDecimal totalFraisDepotGeneral = BigDecimal.ZERO;
        BigDecimal totalCollecteFondsSoutien = BigDecimal.ZERO;
        BigDecimal totalFraisDepotFondsSoutien = BigDecimal.ZERO;

        for (var v : tousVersementsValides) {
            BigDecimal m = v.getMontant() != null ? v.getMontant() : BigDecimal.ZERO;
            BigDecimal fraisDepot = calculerFraisDepot(m);
            boolean estFondsSoutien = v.getMotif() == MotifVersement.FONDS_SOUTIEN
                    || (v.getCampagne() != null && v.getCampagne().toLowerCase().contains("soutien"));
            if (estFondsSoutien) {
                totalCollecteFondsSoutien = totalCollecteFondsSoutien.add(m);
                totalFraisDepotFondsSoutien = totalFraisDepotFondsSoutien.add(fraisDepot);
            } else {
                totalCollecteGeneral = totalCollecteGeneral.add(m);
                totalFraisDepotGeneral = totalFraisDepotGeneral.add(fraisDepot);
            }
        }

        BigDecimal totalDecaisseGeneral = decaissementRepo.sumMontantGeneral();
        BigDecimal totalFraisRetraitGeneral = calculerFraisRetrait(totalDecaisseGeneral);
        BigDecimal totalDecaisseFondsSoutien = decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN");
        BigDecimal totalFraisRetraitFondsSoutien = calculerFraisRetrait(totalDecaisseFondsSoutien);

        BigDecimal soldeGeneral = totalCollecteGeneral
                .subtract(totalFraisDepotGeneral)
                .subtract(totalDecaisseGeneral)
                .subtract(totalFraisRetraitGeneral);
        BigDecimal soldeFondsSoutien = totalCollecteFondsSoutien
                .subtract(totalFraisDepotFondsSoutien)
                .subtract(totalDecaisseFondsSoutien)
                .subtract(totalFraisRetraitFondsSoutien);

        return new BilanTresorerieDto(
                totalCollecteGeneral,
                totalFraisDepotGeneral,
                totalDecaisseGeneral,
                totalFraisRetraitGeneral,
                soldeGeneral,
                totalCollecteFondsSoutien,
                totalFraisDepotFondsSoutien,
                totalDecaisseFondsSoutien,
                totalFraisRetraitFondsSoutien,
                soldeFondsSoutien
        );
    }
}
