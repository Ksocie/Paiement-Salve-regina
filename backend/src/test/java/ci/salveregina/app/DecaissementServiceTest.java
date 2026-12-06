package ci.salveregina.app;

import ci.salveregina.app.application.service.DecaissementService;
import ci.salveregina.app.domain.exception.MetierException;
import ci.salveregina.app.domain.model.MotifVersement;
import ci.salveregina.app.domain.model.StatutVersement;
import ci.salveregina.app.domain.model.Versement;
import ci.salveregina.app.domain.port.out.VersementPersistencePort;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.BilanTresorerieDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerDecaissementDto;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.DecaissementJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecaissementServiceTest {

    @Mock
    private DecaissementJpaRepository decaissementRepo;

    @Mock
    private VersementPersistencePort versementPersistencePort;

    @InjectMocks
    private DecaissementService decaissementService;

    @Test
    @DisplayName("Dépôt de 200 FCFA : déduit 1,5% + 100 F + 1% (105 F) -> solde net 95 FCFA")
    void doitDeduireFraisDepot200FcfaDonne95Fcfa() {
        Versement versement = Versement.builder()
                .reference("SR-TEST-200")
                .nomDonateur("Test Choriste")
                .telephone("+22507000000")
                .montant(new BigDecimal("200"))
                .motif(MotifVersement.COTISATION)
                .statut(StatutVersement.VALIDE)
                .build();

        when(versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null))
                .thenReturn(List.of(versement));
        when(decaissementRepo.sumMontantGeneral()).thenReturn(BigDecimal.ZERO);
        when(decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN")).thenReturn(BigDecimal.ZERO);

        BilanTresorerieDto bilan = decaissementService.calculerBilan();

        assertThat(bilan.totalCollecteGeneral()).isEqualByComparingTo("200");
        assertThat(bilan.totalFraisDepotGeneral()).isEqualByComparingTo("105");
        assertThat(bilan.soldeGeneral()).isEqualByComparingTo("95");
        assertThat(bilan.soldeFondsSoutien()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Fonds de soutien séparé du Solde Général + retrait 1000 FCFA avec 1% frais")
    void doitSeparerFondsSoutienEtAppliquer1PourcentSurRetrait() {
        assertThat(decaissementService.calculerFraisRetrait(new BigDecimal("1000"))).isEqualByComparingTo("10");

        Versement versement = Versement.builder()
                .reference("SR-TEST-2200")
                .nomDonateur("Test Choriste")
                .telephone("+22507000001")
                .montant(new BigDecimal("2200"))
                .motif(MotifVersement.FONDS_SOUTIEN)
                .statut(StatutVersement.VALIDE)
                .build();

        when(versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null))
                .thenReturn(List.of(versement));
        when(decaissementRepo.sumMontantGeneral()).thenReturn(BigDecimal.ZERO);
        when(decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN")).thenReturn(new BigDecimal("1000"));

        BilanTresorerieDto bilan = decaissementService.calculerBilan();

        // Le dépôt Fonds de soutien ne doit PAS créditer le Solde Général
        assertThat(bilan.totalCollecteGeneral()).isEqualByComparingTo("0");
        assertThat(bilan.soldeGeneral()).isEqualByComparingTo("0");

        // 2200 - 155 (frais dépôt) = 2045 net ; retrait 1000 + 10 (1% frais) = 1010 -> solde = 1035
        assertThat(bilan.totalFraisDepotFondsSoutien()).isEqualByComparingTo("155");
        assertThat(bilan.totalDecaisseFondsSoutien()).isEqualByComparingTo("1000");
        assertThat(bilan.totalFraisRetraitFondsSoutien()).isEqualByComparingTo("10");
        assertThat(bilan.soldeFondsSoutien()).isEqualByComparingTo("1035");
    }

    @Test
    @DisplayName("Doit bloquer un retrait qui rendrait le Solde Général négatif")
    void doitBloquerRetraitSiSoldeGeneralInsuffisant() {
        Versement versement = Versement.builder()
                .reference("SR-TEST-200")
                .nomDonateur("Test Choriste")
                .telephone("+22507000000")
                .montant(new BigDecimal("200")) // net = 95 FCFA
                .motif(MotifVersement.COTISATION)
                .statut(StatutVersement.VALIDE)
                .build();

        when(versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null))
                .thenReturn(List.of(versement));
        when(decaissementRepo.sumMontantGeneral()).thenReturn(BigDecimal.ZERO);
        when(decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN")).thenReturn(BigDecimal.ZERO);

        CreerDecaissementDto dto = new CreerDecaissementDto("GENERAL", new BigDecimal("100"), "Achat", "Bénéficiaire", "Admin");

        assertThatThrownBy(() -> decaissementService.enregistrerDecaissement(dto))
                .isInstanceOf(MetierException.class)
                .hasMessageContaining("Retrait bloqué");
        verify(decaissementRepo, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Doit bloquer un retrait qui rendrait le Fonds de Soutien négatif")
    void doitBloquerRetraitSiFondsSoutienInsuffisant() {
        Versement versement = Versement.builder()
                .reference("SR-TEST-1000")
                .nomDonateur("Test Choriste")
                .telephone("+22507000000")
                .montant(new BigDecimal("1000")) // net = 875 FCFA sur Caisse Générale uniquement
                .motif(MotifVersement.COTISATION)
                .statut(StatutVersement.VALIDE)
                .build();

        when(versementPersistencePort.rechercher(null, null, StatutVersement.VALIDE, null, null, null))
                .thenReturn(List.of(versement));
        when(decaissementRepo.sumMontantGeneral()).thenReturn(BigDecimal.ZERO);
        when(decaissementRepo.sumMontantByTypeFonds("FONDS_SOUTIEN")).thenReturn(BigDecimal.ZERO);

        CreerDecaissementDto dto = new CreerDecaissementDto("FONDS_SOUTIEN", new BigDecimal("100"), "Aide", "Choriste", "Admin");

        assertThatThrownBy(() -> decaissementService.enregistrerDecaissement(dto))
                .isInstanceOf(MetierException.class)
                .hasMessageContaining("Fonds de Soutien");
        verify(decaissementRepo, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
