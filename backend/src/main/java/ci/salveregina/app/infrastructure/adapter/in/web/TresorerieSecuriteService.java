package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.*;
import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;
import ci.salveregina.app.infrastructure.adapter.out.persistence.repository.CompteTresorierJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service de gestion de la sécurité, de l'authentification des Trésorières & Administrateurs
 * et de la gestion des comptes autorisés pour la Chorale Salve Regina.
 */
@Service
public class TresorerieSecuriteService {

    private static final Logger log = LoggerFactory.getLogger(TresorerieSecuriteService.class);
    private static final String SEL_SECURITE = "SALVE_REGINA_SECURE_SALT_2026_";

    private final CompteTresorierJpaRepository compteRepo;
    private final String fallbackPin;

    // Stockage en mémoire des sessions actives : Clé = Token, Valeur = SessionUtilisateur
    private final Map<String, SessionUtilisateur> sessionsActives = new ConcurrentHashMap<>();

    public record SessionUtilisateur(
            String token,
            String identifiant,
            String nom,
            String role,
            Instant expiration
    ) {}

    public TresorerieSecuriteService(
            CompteTresorierJpaRepository compteRepo,
            @Value("${app.tresorerie.pin:202620}") String fallbackPin
    ) {
        this.compteRepo = compteRepo;
        this.fallbackPin = fallbackPin;
    }

    /**
     * Authentifie un utilisateur (Trésorière ou Admin) par son identifiant et son mot de passe.
     */
    @Transactional
    public ReponseConnexionDto authentifier(String identifiant, String motDePasse) {
        if (identifiant == null || identifiant.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return new ReponseConnexionDto(false, null, null, null, null, "Identifiant et mot de passe requis.");
        }

        String idNettoye = identifiant.trim();
        String mdpNettoye = motDePasse.trim();

        // 1. Recherche par identifiant en base
        Optional<CompteTresorierEntity> optCompte = compteRepo.findByIdentifiantIgnoreCase(idNettoye);
        if (optCompte.isPresent()) {
            CompteTresorierEntity compte = optCompte.get();

            if (!compte.isActif()) {
                return new ReponseConnexionDto(false, null, null, null, null, "Ce compte a été suspendu par l'administrateur.");
            }

            String hashAttendu = compte.getMotDePasseHash();
            String hashSaisi = hacherMotDePasse(mdpNettoye);

            // Vérification mot de passe haché (ou mot de passe en clair de secours)
            if (hashAttendu.equals(hashSaisi) || hashAttendu.equals(mdpNettoye)) {
                // Si stocké en clair, migration immédiate vers le format haché
                if (hashAttendu.equals(mdpNettoye)) {
                    compte.setMotDePasseHash(hashSaisi);
                }
                compte.setDateDerniereConnexion(Instant.now());
                compteRepo.save(compte);

                String token = "SR-SES-" + UUID.randomUUID();
                Instant expiration = Instant.now().plus(Duration.ofHours(24));
                sessionsActives.put(token, new SessionUtilisateur(token, compte.getIdentifiant(), compte.getNom(), compte.getRole(), expiration));

                log.info("Connexion réussie pour {} (Rôle: {})", compte.getIdentifiant(), compte.getRole());
                return new ReponseConnexionDto(true, token, compte.getNom(), compte.getIdentifiant(), compte.getRole(), "Connexion réussie.");
            }
        }

        // 2. Fallback de secours PIN configuré
        if (fallbackPin != null && (fallbackPin.equals(mdpNettoye) || fallbackPin.equals(idNettoye))) {
            String token = "SR-SES-FALLBACK-" + UUID.randomUUID();
            Instant expiration = Instant.now().plus(Duration.ofHours(24));
            sessionsActives.put(token, new SessionUtilisateur(token, "tresorerie", "Trésorerie Salve Regina", "ROLE_TRESORERIE", expiration));
            return new ReponseConnexionDto(true, token, "Trésorerie Salve Regina", "tresorerie", "ROLE_TRESORERIE", "Connexion via code de secours.");
        }

        return new ReponseConnexionDto(false, null, null, null, null, "Identifiant ou mot de passe incorrect.");
    }

    /**
     * Vérifie si un jeton correspond à une session active et valide.
     */
    public boolean verifierAcces(String tokenOuPin) {
        if (tokenOuPin == null || tokenOuPin.isBlank()) {
            return false;
        }
        String clean = tokenOuPin.trim();

        SessionUtilisateur session = sessionsActives.get(clean);
        if (session != null) {
            if (Instant.now().isBefore(session.expiration())) {
                return true;
            } else {
                sessionsActives.remove(clean);
            }
        }

        return fallbackPin != null && fallbackPin.equals(clean);
    }

    /**
     * Vérifie si le jeton appartient à un Administrateur.
     */
    public boolean estAdmin(String token) {
        if (token == null || token.isBlank()) return false;
        SessionUtilisateur session = sessionsActives.get(token.trim());
        return session != null && Instant.now().isBefore(session.expiration()) && "ROLE_ADMIN".equalsIgnoreCase(session.role());
    }

    /**
     * Obtient les détails de la session courante.
     */
    public Optional<SessionUtilisateur> obtenirSession(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        SessionUtilisateur session = sessionsActives.get(token.trim());
        if (session != null && Instant.now().isBefore(session.expiration())) {
            return Optional.of(session);
        }
        return Optional.empty();
    }

    /**
     * Déconnecte une session.
     */
    public void deconnecter(String token) {
        if (token != null) {
            sessionsActives.remove(token.trim());
        }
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

        CompteTresorierEntity entity = CompteTresorierEntity.builder()
                .identifiant(idNettoye)
                .nom(dto.nom().trim())
                .telephone(dto.telephone() != null ? dto.telephone().trim() : null)
                .motDePasseHash(hacherMotDePasse(dto.motDePasse().trim()))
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

        // Si désactivé, invalider les sessions actives de ce compte
        if (!saved.isActif()) {
            sessionsActives.entrySet().removeIf(entry -> entry.getValue().identifiant().equalsIgnoreCase(saved.getIdentifiant()));
        }

        return CompteDto.depuisEntity(saved);
    }

    @Transactional
    public void reinitialiserMotDePasse(Long id, String nouveauMdp) {
        if (nouveauMdp == null || nouveauMdp.trim().length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit comporter au moins 4 caractères.");
        }
        CompteTresorierEntity compte = compteRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable (ID: " + id + ")"));

        compte.setMotDePasseHash(hacherMotDePasse(nouveauMdp.trim()));
        compteRepo.save(compte);

        // Invalider les sessions en cours pour forcer la reconnexion avec le nouveau mot de passe
        sessionsActives.entrySet().removeIf(entry -> entry.getValue().identifiant().equalsIgnoreCase(compte.getIdentifiant()));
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
        sessionsActives.entrySet().removeIf(entry -> entry.getValue().identifiant().equalsIgnoreCase(compte.getIdentifiant()));
    }

    public static String hacherMotDePasse(String mdp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((SEL_SECURITE + mdp).getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Erreur de hachage du mot de passe", e);
        }
    }
}
