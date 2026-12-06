package ci.salveregina.app.infrastructure.adapter.out.persistence.repository;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.DecaissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DecaissementJpaRepository extends JpaRepository<DecaissementEntity, Long> {

    List<DecaissementEntity> findAllByOrderByDateCreationDesc();

    List<DecaissementEntity> findByTypeFondsOrderByDateCreationDesc(String typeFonds);

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM DecaissementEntity d WHERE d.typeFonds = :typeFonds")
    BigDecimal sumMontantByTypeFonds(String typeFonds);

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM DecaissementEntity d WHERE UPPER(d.typeFonds) <> 'FONDS_SOUTIEN'")
    BigDecimal sumMontantGeneral();

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM DecaissementEntity d")
    BigDecimal sumMontantTotal();
}
