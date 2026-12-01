package tn.esprit.marketplace1.entity;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.marketplace1.entity.enums.StatutReservation;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ID de l'utilisateur acheteur (Keycloak). */
    @Column(nullable = false)
    private Long acheteurId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservation statut;

    @Column(nullable = false)
    private LocalDateTime dateReservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "annonce_id", nullable = false)
    private Annonce annonce;

    @PrePersist
    void onCreate() {
        if (dateReservation == null) dateReservation = LocalDateTime.now();
        if (statut == null) statut = StatutReservation.EN_ATTENTE;
    }
}
