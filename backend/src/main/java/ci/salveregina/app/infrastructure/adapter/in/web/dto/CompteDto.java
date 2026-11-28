package ci.salveregina.app.infrastructure.adapter.in.web.dto;

import ci.salveregina.app.infrastructure.adapter.out.persistence.entity.CompteTresorierEntity;

import java.time.Instant;

public record CompteDto(
        Long id,
        String identifiant,
        String nom,
        String telephone,
        String role,
        boolean actif,
        Instant dateCreation,
        Instant dateDerniereConnexion
) {
    public static CompteDto depuisEntity(CompteTresorierEntity entity) {
        return new CompteDto(
                entity.getId(),
                entity.getIdentifiant(),
                entity.getNom(),
                entity.getTelephone(),
                entity.getRole(),
                entity.isActif(),
                entity.getDateCreation(),
                entity.getDateDerniereConnexion()
        );
    }
}
