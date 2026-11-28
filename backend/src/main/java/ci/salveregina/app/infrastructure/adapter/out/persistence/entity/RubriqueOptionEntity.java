package ci.salveregina.app.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Entité représentant une option dynamique de rubrique :
 * - ACTION_SOCIALE (Naissance, Mariage, Décès, etc.)
 * - ACTION_CARITATIVE (Don orphelinat, Visite aux malades, etc.)
 * - EVENEMENT (Fête de fin d'année, Anniversaire, etc.)
 */
@Entity
@Table(
        name = "rubriques_options",
        indexes = {
                @Index(name = "idx_rubrique_option_type", columnList = "type_rubrique"),
                @Index(name = "idx_rubrique_option_actif", columnList = "actif")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RubriqueOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_rubrique", nullable = false, length = 40)
    private String typeRubrique; // ACTION_SOCIALE, ACTION_CARITATIVE, EVENEMENT

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Boolean actif = true;

    @Column(name = "date_creation", nullable = false)
    @Builder.Default
    private Instant dateCreation = Instant.now();
}
