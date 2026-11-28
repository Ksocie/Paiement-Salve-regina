package ci.salveregina.app.domain.model;

import java.time.Instant;

/**
 * Modèle domaine représentant un compte trésorière ou administrateur.
 */
public record CompteTresorier(
        Long id,
        String identifiant,
        String nom,
        String telephone,
        String role,
        boolean actif,
        Instant dateCreation,
        Instant dateDerniereConnexion
) {
    public boolean estAdmin() {
        return "ROLE_ADMIN".equalsIgnoreCase(role);
    }
}
