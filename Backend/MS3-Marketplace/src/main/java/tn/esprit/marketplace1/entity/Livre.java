package tn.esprit.marketplace1.entity;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.marketplace1.entity.enums.EtatLivre;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livre")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    private String auteur;

    @Column(length = 20)
    private String isbn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NiveauScolaire niveau;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatLivre etat;

    /** Catégorie 1 -- 0..* Livre */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    /** Livre 1 -- 0..* Annonce */
    @OneToMany(mappedBy = "livre")
    @Builder.Default
    private List<Annonce> annonces = new ArrayList<>();
}
