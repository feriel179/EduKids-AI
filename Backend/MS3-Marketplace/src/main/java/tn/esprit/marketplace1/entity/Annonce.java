package tn.esprit.marketplace1.entity;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "annonce")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ID de l'utilisateur vendeur (Keycloak). */
    @Column(nullable = false)
    private Long vendeurId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutAnnonce statut;

    @Column(nullable = false)
    private LocalDateTime datePublication;

    /** Livre 1 -- 0..* Annonce */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    /** Annonce 1 -- 0..* PhotoAnnonce */
    @OneToMany(mappedBy = "annonce", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    @Builder.Default
    private List<PhotoAnnonce> photos = new ArrayList<>();

    /** Annonce 1 -- 0..* Reservation */
    @OneToMany(mappedBy = "annonce", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateReservation DESC")
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (datePublication == null) datePublication = LocalDateTime.now();
        if (statut == null) statut = StatutAnnonce.DISPONIBLE;
    }
}
