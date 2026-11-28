package ci.salveregina.app.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "comptes_tresorerie")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompteTresorierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identifiant", length = 80, nullable = false, unique = true)
    private String identifiant;

    @Column(name = "nom", length = 120, nullable = false)
    private String nom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "mot_de_passe_hash", length = 255, nullable = false)
    private String motDePasseHash;

    @Column(name = "role", length = 40, nullable = false)
    private String role; // "ROLE_ADMIN" ou "ROLE_TRESORERIE"

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @Column(name = "date_derniere_connexion")
    private Instant dateDerniereConnexion;
}
