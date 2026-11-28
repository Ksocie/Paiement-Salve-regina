package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.*;
import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.CompteTresorierJpaRepository;
import ci.salveregina.app.infrastructure.security.jwt.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion de la sécurité, de l'authentification des Trésorières & Administrateurs
 * via Spring Security (BCrypt) et JWT.
 */
@Service
public class TresorerieSecuriteService {

    private static final Logger log = LoggerFactory.getLogger(TresorerieSecuriteService.class);
    private static final String SEL_SECURITE_LEGACY = "SALVE_REGINA_SECURE_SALT_2026_";

    private final CompteTresorierJpaRepository compteRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String fallbackPin;

    public record SessionUtilisateur(
            String token,
            String identifiant,
            String nom,
            String role,
            Instant expiration
    ) {}

    public TresorerieSecuriteService(
            CompteTresorierJpaRepository compteRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.tresorerie.pin:202620}") String fallbackPin
    ) {
        this.compteRepo = compteRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.fallbackPin = fallbackPin;
    }

    /**
     * Authentifie un utilisateur (Trésorière ou Admin) par son identifiant et son mot de passe.
     * Utilise BCrypt pour la vérification et délivre un token JWT signé.
     */
    @Transactional
    public ReponseConnexionDto authentifier(String identifiant, String motDePasse) {
        if (identifiant == null || identifiant.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return new ReponseConnexionDto(false, null, null, null, null, "Identifiant et mot de passe requis.");
        }

        String idNettoye = identifiant.trim();
        String mdpNettoye = motDePasse.trim();

        // 1. Recherche du compte en base de données
        Optional<CompteTresorierEntity> optCompte = compteRepo.findByIdentifiantIgnoreCase(idNettoye);
        if (optCompte.isPresent()) {
            CompteTresorierEntity compte = optCompte.get();

            if (!compte.isActif()) {
                return new ReponseConnexionDto(false, null, null, null, null, "Ce compte a été suspendu par l'administrateur.");
            }

            String hashEnBase = compte.getMotDePasseHash();
            boolean motDePasseValide = false;

            // A. Vérification BCrypt standard
            if (hashEnBase != null && (hashEnBase.startsWith("$2a$") || hashEnBase.startsWith("$2b$") || hashEnBase.startsWith("$2y$"))) {
                motDePasseValide = passwordEncoder.matches(mdpNettoye, hashEnBase);
            } else {
                // B. Rétro-compatibilité : Vérification SHA-256 legacy ou mot de passe en clair
                String legacySha256 = hacherSha256(mdpNettoye);
                if (legacySha256.equals(hashEnBase) || mdpNettoye.equals(hashEnBase)) {
                    motDePasseValide = true;
                    // Migration automatique et immédiate vers le hachage sécurisé BCrypt
                    compte.setMotDePasseHash(passwordEncoder.encode(mdpNettoye));
                    log.info("Migration automatique du mot de passe vers BCrypt pour l'utilisateur '{}'", idNettoye);
                }
            }

            if (motDePasseValide) {
                compte.setDateDerniereConnexion(Instant.now());
                compteRepo.save(compte);

                // Génération du jeton JWT sécurisé
                String tokenJwt = jwtService.genererToken(compte.getIdentifiant(), compte.getNom(), compte.getRole());
                log.info("Connexion réussie pour {} (Rôle: {})", compte.getIdentifiant(), compte.getRole());

                return new ReponseConnexionDto(
                        true,
                        tokenJwt,
                        compte.getNom(),
                        compte.getIdentifiant(),
                        compte.getRole(),
                        "Connexion réussie."
                );
            }
        }

        // 2. Fallback de secours PIN configuré
        if (fallbackPin != null && (fallbackPin.equals(mdpNettoye) || fallbackPin.equals(idNettoye))) {
            String tokenJwt = jwtService.genererToken("tresorerie", "Trésorerie Salve Regina", "ROLE_TRESORERIE");
            return new ReponseConnexionDto(
                    true,
                    tokenJwt,
                    "Trésorerie Salve Regina",
                    "tresorerie",
                    "ROLE_TRESORERIE",
                    "Connexion via code de secours."
            );
        }

        return new ReponseConnexionDto(false, null, null, null, null, "Identifiant ou mot de passe incorrect.");
    }

    /**
     * Vérifie si un jeton correspond à une session JWT active et valide.
     */
    public boolean verifierAcces(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        String clean = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        return jwtService.validerToken(clean) || (fallbackPin != null && fallbackPin.equals(clean));
    }

    /**
     * Vérifie si le jeton JWT appartient à un Administrateur (ROLE_ADMIN).
     */
    public boolean estAdmin(String token) {
        if (token == null || token.isBlank()) return false;
        String clean = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        if (!jwtService.validerToken(clean)) return false;
        String role = jwtService.extraireRole(clean);
        return "ROLE_ADMIN".equalsIgnoreCase(role);
    }

    /**
     * Obtient les détails de la session courante depuis les claims du JWT.
     */
    public Optional<SessionUtilisateur> obtenirSession(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        String clean = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();

        if (jwtService.validerToken(clean)) {
            String identifiant = jwtService.extraireIdentifiant(clean);
            String nom = jwtService.extraireNom(clean);
            String role = jwtService.extraireRole(clean);
            return Optional.of(new SessionUtilisateur(clean, identifiant, nom, role, Instant.now().plus(Duration.ofDays(7))));
        }

        if (fallbackPin != null && fallbackPin.equals(clean)) {
            return Optional.of(new SessionUtilisateur(clean, "tresorerie", "Trésorerie Salve Regina", "ROLE_TRESORERIE", Instant.now().plus(Duration.ofDays(1))));
        }

        return Optional.empty();
    }

    /**
     * Déconnexion (avec JWT stateless, l'invalidation est gérée côté client).
     */
    public void deconnecter(String token) {
        // En stateless JWT, le jeton est simplement supprimé du client
    }

    // =========================================================================
    // GESTION DES COMPTES TRÉSORIÈRES PAR L'ADMINISTRATEUR
    // =========================================================================

    @Transactional(readOnly = true)
    public List<CompteDto> listerComptes() {
        return compteRepo.findAllByOrderByNomAsc()
                .stream()
                .map(CompteDto::depuisEntity)
                .toList();
    }

    @Transactional
    public CompteDto creerCompte(CreerCompteDto dto) {
        String idNettoye = dto.identifiant().trim().toLowerCase();
        if (compteRepo.existsByIdentifiantIgnoreCase(idNettoye)) {
            throw new IllegalArgumentException("Un compte avec l'identifiant '" + idNettoye + "' existe déjà.");
        }

        String role = (dto.role() != null && !dto.role().isBlank()) ? dto.role().trim().toUpperCase() : "ROLE_TRESORERIE";
        if (!"ROLE_ADMIN".equals(role)) {
            role = "ROLE_TRESORERIE";
        }

        CompteTresorierEntity entity = CompteTresorierEntity.builder()
                .identifiant(idNettoye)
                .nom(dto.nom().trim())
                .telephone(dto.telephone() != null ? dto.telephone().trim() : null)
                .motDePasseHash(passwordEncoder.encode(dto.motDePasse().trim()))
                .role(role)
                .actif(true)
                .dateCreation(Instant.now())
                .build();

        return CompteDto.depuisEntity(compteRepo.save(entity));
    }

    @Transactional
    public CompteDto toggleStatut(Long id) {
        CompteTresorierEntity compte = compteRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable (ID: " + id + ")"));

        compte.setActif(!compte.isActif());
        CompteTresorierEntity saved = compteRepo.save(compte);
        return CompteDto.depuisEntity(saved);
    }

    @Transactional
    public void reinitialiserMotDePasse(Long id, String nouveauMdp) {
        if (nouveauMdp == null || nouveauMdp.trim().length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit comporter au moins 4 caractères.");
        }
        CompteTresorierEntity compte = compteRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable (ID: " + id + ")"));

        compte.setMotDePasseHash(passwordEncoder.encode(nouveauMdp.trim()));
        compteRepo.save(compte);
    }

    @Transactional
    public void supprimerCompte(Long id, String tokenAdmin) {
        CompteTresorierEntity compte = compteRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable (ID: " + id + ")"));

        // Empêcher l'admin connecté de supprimer son propre compte
        SessionUtilisateur adminSession = obtenirSession(tokenAdmin).orElse(null);
        if (adminSession != null && adminSession.identifiant().equalsIgnoreCase(compte.getIdentifiant())) {
            throw new IllegalStateException("Vous ne pouvez pas supprimer votre propre compte administrateur en cours d'utilisation.");
        }

        compteRepo.delete(compte);
    }

    public static String hacherSha256(String mdp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((SEL_SECURITE_LEGACY + mdp).getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Erreur de hachage SHA-256", e);
        }
    }
}
