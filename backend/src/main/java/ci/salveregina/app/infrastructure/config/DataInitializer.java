package ci.salveregina.app.infrastructure.config;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.CompteTresorierJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final CompteTresorierJpaRepository compteRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            JdbcTemplate jdbcTemplate,
            CompteTresorierJpaRepository compteRepo,
            PasswordEncoder passwordEncoder
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.compteRepo = compteRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Supprimer d'éventuelles contraintes CHECK obsolètes créées par Hibernate lors des versions précédentes
        executerSansEchec("ALTER TABLE versements DROP CONSTRAINT IF EXISTS versements_motif_check");
        executerSansEchec("ALTER TABLE versements DROP CONSTRAINT IF EXISTS versements_statut_check");
        executerSansEchec("ALTER TABLE versements DROP CONSTRAINT IF EXISTS versements_pupitre_check");
        executerSansEchec("ALTER TABLE versements DROP CONSTRAINT IF EXISTS versements_operateur_check");
        executerSansEchec("ALTER TABLE campagnes_motifs DROP CONSTRAINT IF EXISTS campagnes_motifs_type_motif_check");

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

            // Initialisation des comptes Administrateur et Trésorerie avec BCrypt
            initialiserComptes();

            log.info("Migration des colonnes versements et comptes vérifiée avec succès.");
        } catch (Exception e) {
            log.warn("Note sur l'initialisation des données: {}", e.getMessage());
        }
        log.info("Démarrage du système avec Spring Security & JWT. Prêt pour les transactions réelles.");
    }

    private void executerSansEchec(String sql) {
        try {
            jdbcTemplate.execute(sql);
        } catch (Exception e) {
            log.debug("SQL ignoré ({}): {}", sql, e.getMessage());
        }
    }

    private void initialiserComptes() {
        try {
            // 1. Compte Administrateur par défaut (admin / Admin@2026)
            var optAdmin = compteRepo.findByIdentifiantIgnoreCase("admin");
            if (optAdmin.isEmpty()) {
                CompteTresorierEntity admin = CompteTresorierEntity.builder()
                        .identifiant("admin")
                        .nom("Administrateur Salve Regina")
                        .telephone("0700000001")
                        .motDePasseHash(passwordEncoder.encode("Admin@2026"))
                        .role("ROLE_ADMIN")
                        .actif(true)
                        .dateCreation(Instant.now())
                        .build();
                compteRepo.save(admin);
                log.info("Compte administrateur 'admin' initialisé avec succès (BCrypt).");
            } else {
                CompteTresorierEntity admin = optAdmin.get();
                if (admin.getMotDePasseHash() == null || !admin.getMotDePasseHash().startsWith("$2")) {
                    admin.setMotDePasseHash(passwordEncoder.encode("Admin@2026"));
                    admin.setRole("ROLE_ADMIN");
                    admin.setActif(true);
                    compteRepo.save(admin);
                    log.info("Compte 'admin' migré vers BCrypt avec succès.");
                }
            }

            // 2. Compte Trésorerie par défaut (tresorerie / 202620)
            var optTreso = compteRepo.findByIdentifiantIgnoreCase("tresorerie");
            if (optTreso.isEmpty()) {
                CompteTresorierEntity treso = CompteTresorierEntity.builder()
                        .identifiant("tresorerie")
                        .nom("Trésorerie Salve Regina")
                        .telephone("0700000000")
                        .motDePasseHash(passwordEncoder.encode("202620"))
                        .role("ROLE_TRESORERIE")
                        .actif(true)
                        .dateCreation(Instant.now())
                        .build();
                compteRepo.save(treso);
                log.info("Compte trésorerie 'tresorerie' initialisé avec succès (BCrypt).");
            } else {
                CompteTresorierEntity treso = optTreso.get();
                if (treso.getMotDePasseHash() == null || !treso.getMotDePasseHash().startsWith("$2")) {
                    treso.setMotDePasseHash(passwordEncoder.encode("202620"));
                    treso.setRole("ROLE_TRESORERIE");
                    treso.setActif(true);
                    compteRepo.save(treso);
                    log.info("Compte 'tresorerie' migré vers BCrypt avec succès.");
                }
            }
        } catch (Exception e) {
            log.warn("Note initialisation des comptes: {}", e.getMessage());
        }
    }
}
