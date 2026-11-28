package ci.salveregina.app.infrastructure.config;

import ci.salveregina.app.infrastructure.adapter.in.web.TresorerieSecuriteService;
import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.CompteTresorierJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final CompteTresorierJpaRepository compteRepo;

    public DataInitializer(JdbcTemplate jdbcTemplate, CompteTresorierJpaRepository compteRepo) {
        this.jdbcTemplate = jdbcTemplate;
        this.compteRepo = compteRepo;
    }

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("ALTER TABLE versements ADD COLUMN IF NOT EXISTS annee integer DEFAULT 2026");
            jdbcTemplate.execute("ALTER TABLE versements ADD COLUMN IF NOT EXISTS campagne varchar(120)");
            jdbcTemplate.execute("UPDATE versements SET annee = 2026 WHERE annee IS NULL");
            // Nettoyage immédiat des anciennes transactions de test
            int supprimes = jdbcTemplate.update("DELETE FROM versements WHERE telephone = '0700000000' OR nom_donateur ILIKE '%test%' OR date_creation < '2026-10-10 06:15:00'");
            if (supprimes > 0) {
                log.info("Période de test terminée: {} versement(s) de test supprimé(s).", supprimes);
            }
            // Réinitialisation du code PIN Trésorerie à 202620
            try {
                jdbcTemplate.execute("INSERT INTO parametres_securite (cle, valeur, date_modification) VALUES ('TRESORERIE_PIN', '202620', NOW()) ON CONFLICT (cle) DO UPDATE SET valeur = '202620', date_modification = NOW()");
                log.info("Code PIN Trésorerie réinitialisé avec succès à 202620.");
            } catch (Exception e) {
                log.warn("Note réinitialisation PIN: {}", e.getMessage());
            }

            // Initialisation des comptes Administrateur et Trésorerie
            initialiserComptes();

            log.info("Migration des colonnes versements et comptes vérifiée avec succès.");
        } catch (Exception e) {
            log.warn("Note sur l'initialisation des données: {}", e.getMessage());
        }
        log.info("Démarrage du système sans injection de données statiques. Prêt pour les transactions réelles.");
    }

    private void initialiserComptes() {
        try {
            // 1. Compte Administrateur par défaut
            if (!compteRepo.existsByIdentifiantIgnoreCase("admin")) {
                CompteTresorierEntity admin = CompteTresorierEntity.builder()
                        .identifiant("admin")
                        .nom("Administrateur Salve Regina")
                        .telephone("0700000001")
                        .motDePasseHash(TresorerieSecuriteService.hacherMotDePasse("Admin@2026"))
                        .role("ROLE_ADMIN")
                        .actif(true)
                        .dateCreation(Instant.now())
                        .build();
                compteRepo.save(admin);
                log.info("Compte administrateur 'admin' initialisé avec succès.");
            }

            // 2. Compte Trésorerie par défaut
            if (!compteRepo.existsByIdentifiantIgnoreCase("tresorerie")) {
                CompteTresorierEntity treso = CompteTresorierEntity.builder()
                        .identifiant("tresorerie")
                        .nom("Trésorerie Salve Regina")
                        .telephone("0700000000")
                        .motDePasseHash(TresorerieSecuriteService.hacherMotDePasse("202620"))
                        .role("ROLE_TRESORERIE")
                        .actif(true)
                        .dateCreation(Instant.now())
                        .build();
                compteRepo.save(treso);
                log.info("Compte trésorerie 'tresorerie' initialisé avec succès.");
            }
        } catch (Exception e) {
            log.warn("Note initialisation des comptes: {}", e.getMessage());
        }
    }
}
