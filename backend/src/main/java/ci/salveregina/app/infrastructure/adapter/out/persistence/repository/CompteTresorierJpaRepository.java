package ci.salveregina.app.infrastructure.adapter.out.persistence.repository;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompteTresorierJpaRepository extends JpaRepository<CompteTresorierEntity, Long> {

    Optional<CompteTresorierEntity> findByIdentifiantIgnoreCase(String identifiant);

    boolean existsByIdentifiantIgnoreCase(String identifiant);

    List<CompteTresorierEntity> findAllByOrderByNomAsc();
}
