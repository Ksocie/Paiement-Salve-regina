package ci.salveregina.app.application.service;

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
        String ref = "DEC-" + Year.now().getValue() + "-" + (100000 + random.nextInt(900000));
        DecaissementEntity entity = DecaissementEntity.builder()
                .reference(ref)
                .typeFonds(dto.typeFonds() != null ? dto.typeFonds().trim().toUpperCase() : "GENERAL")
                .montant(dto.montant())
                .motif(dto.motif())
                .beneficiaire(dto.beneficiaire())
                .auteur(dto.auteur())
                .dateCreation(Instant.now())
                .build();
        return DecaissementDto.depuisEntity(decaissementRepo.save(entity));
    }

    public void supprimerDecaissement(Long id) {
        decaissementRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BilanTresorerieDto calculerBilan() {
        var tousVersementsValides = versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null);

        BigDecimal totalCollecteGeneral = BigDecimal.ZERO;
        BigDecimal totalCollecteFondsSoutien = BigDecimal.ZERO;

        for (var v : tousVersementsValides) {
            BigDecimal m = v.getMontant() != null ? v.getMontant() : BigDecimal.ZERO;
            totalCollecteGeneral = totalCollecteGeneral.add(m);
            if (v.getMotif() == MotifVersement.FONDS_SOUTIEN
                    || (v.getCampagne() != null && v.getCampagne().toLowerCase().contains("soutien"))) {
                totalCollecteFondsSoutien = totalCollecteFondsSoutien.add(m);
            }
        }

        BigDecimal totalDecaisseTotal = decaissementRepo.sumMontantTotal();
        BigDecimal totalDecaisseFondsSoutien = decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN");

        BigDecimal soldeGeneral = totalCollecteGeneral.subtract(totalDecaisseTotal);
        BigDecimal soldeFondsSoutien = totalCollecteFondsSoutien.subtract(totalDecaisseFondsSoutien);

        return new BilanTresorerieDto(
                totalCollecteGeneral,
                totalDecaisseTotal,
                soldeGeneral,
                totalCollecteFondsSoutien,
                totalDecaisseFondsSoutien,
                soldeFondsSoutien
        );
    }
}
