package ci.salveregina.app.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "decaissements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DecaissementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String reference;

    @Column(name = "type_fonds", nullable = false, length = 30)
    private String typeFonds; // "FONDS_SOUTIEN" ou "GENERAL"

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 255)
    private String motif;

    @Column(length = 60)
    private String rubrique;

    @Column(length = 120)
    private String beneficiaire;

    @Column(length = 120)
    private String auteur;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;
}
