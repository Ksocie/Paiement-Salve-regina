package ci.salveregina.app.application.service;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerRubriqueOptionDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.RubriqueOptionDto;
import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.RubriqueOptionEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.RubriqueOptionJpaRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class RubriqueOptionService {

    private static final Logger log = LoggerFactory.getLogger(RubriqueOptionService.class);

    private final RubriqueOptionJpaRepository repository;

    public RubriqueOptionService(RubriqueOptionJpaRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    @Transactional
    public void initialiserParDefaut() {
        if (repository.count() == 0) {
            log.info("Initialisation des options par défaut pour les rubriques...");
            List<RubriqueOptionEntity> defauts = List.of(
                    // 1. Actions Sociales
                    RubriqueOptionEntity.builder()
                            .typeRubrique("ACTION_SOCIALE")
                            .titre("Naissance")
                            .description("Soutien et félicitations pour une naissance")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),
                    RubriqueOptionEntity.builder()
                            .typeRubrique("ACTION_SOCIALE")
                            .titre("Mariage")
                            .description("Participation et félicitations pour un mariage")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),
                    RubriqueOptionEntity.builder()
                            .typeRubrique("ACTION_SOCIALE")
                            .titre("Décès")
                            .description("Condoléances et solidarité pour un deuil")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),

                    // 2. Actions Caritatives
                    RubriqueOptionEntity.builder()
                            .typeRubrique("ACTION_CARITATIVE")
                            .titre("Don orphelinat")
                            .description("Collecte de dons pour les orphelinats partenaires")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),
                    RubriqueOptionEntity.builder()
                            .typeRubrique("ACTION_CARITATIVE")
                            .titre("Visite aux malades")
                            .description("Solidarité et aides financières pour les malades")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),

                    // 3. Événements (par défaut : Fête de fin d'année et Anniversaire)
                    RubriqueOptionEntity.builder()
                            .typeRubrique("EVENEMENT")
                            .titre("Fête de fin d'année")
                            .description("Célébration festive de fin d'année avec les choristes")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build(),
                    RubriqueOptionEntity.builder()
                            .typeRubrique("EVENEMENT")
                            .titre("Anniversaire")
                            .description("Fête d'anniversaire de la chorale ou des membres")
                            .actif(true)
                            .dateCreation(Instant.now())
                            .build()
            );
            repository.saveAll(defauts);
            log.info("Options de rubriques par défaut créées avec succès (7 entrées).");
        }
    }

    @Transactional(readOnly = true)
    public List<RubriqueOptionDto> listerActives() {
        return repository.findByActifTrueOrderByDateCreationAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RubriqueOptionDto> listerToutes() {
        return repository.findAllByOrderByDateCreationDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public RubriqueOptionDto creerOption(CreerRubriqueOptionDto dto) {
        String type = dto.typeRubrique().trim().toUpperCase();
        if (!List.of("ACTION_SOCIALE", "ACTION_CARITATIVE", "EVENEMENT").contains(type)) {
            throw new IllegalArgumentException("Type de rubrique non reconnu : " + type);
        }

        RubriqueOptionEntity entity = RubriqueOptionEntity.builder()
                .typeRubrique(type)
                .titre(dto.titre().trim())
                .description(dto.description() != null ? dto.description().trim() : null)
                .actif(true)
                .dateCreation(Instant.now())
                .build();

        RubriqueOptionEntity saved = repository.save(entity);
        log.info("Nouvelle option de rubrique créée : [{}] {}", saved.getTypeRubrique(), saved.getTitre());
        return toDto(saved);
    }

    @Transactional
    public RubriqueOptionDto modifierOption(Long id, CreerRubriqueOptionDto dto) {
        RubriqueOptionEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Option de rubrique introuvable : ID " + id));
        if (dto.titre() != null && !dto.titre().isBlank()) {
            entity.setTitre(dto.titre().trim());
        }
        if (dto.description() != null) {
            entity.setDescription(dto.description().trim());
        }
        RubriqueOptionEntity saved = repository.save(entity);
        log.info("Option de rubrique modifiée : ID {} - Titre: {}, Description: {}", id, saved.getTitre(), saved.getDescription());
        return toDto(saved);
    }

    @Transactional
    public void supprimerOption(Long id) {
        repository.deleteById(id);
        log.info("Option de rubrique supprimée : ID {}", id);
    }

    @Transactional
    public RubriqueOptionDto toggleActif(Long id) {
        RubriqueOptionEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Option de rubrique introuvable : ID " + id));
        entity.setActif(!Boolean.TRUE.equals(entity.getActif()));
        return toDto(repository.save(entity));
    }

    private RubriqueOptionDto toDto(RubriqueOptionEntity entity) {
        return new RubriqueOptionDto(
                entity.getId(),
                entity.getTypeRubrique(),
                entity.getTitre(),
                entity.getDescription(),
                entity.getActif(),
                entity.getDateCreation()
        );
    }
}
