package ci.salveregina.app.infrastructure.adapter.out.persistence.repository;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.RubriqueOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RubriqueOptionJpaRepository extends JpaRepository<RubriqueOptionEntity, Long> {

    List<RubriqueOptionEntity> findByActifTrueOrderByDateCreationAsc();

    List<RubriqueOptionEntity> findByTypeRubriqueAndActifTrueOrderByDateCreationAsc(String typeRubrique);

    List<RubriqueOptionEntity> findAllByOrderByDateCreationDesc();
}
