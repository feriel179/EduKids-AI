package tn.esprit.marketplace1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.marketplace1.entity.Annonce;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;

import java.math.BigDecimal;
import java.util.List;

public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    boolean existsByLivreId(Long livreId);

    List<Annonce> findByVendeurIdOrderByDatePublicationDesc(Long vendeurId);

    /** Recherche par niveau, matière (catégorie), mot-clé, prix max et statut. Tous les filtres sont optionnels. */
    @Query("""
            select a from Annonce a
            join a.livre l
            join l.categorie c
            where (:niveau is null or l.niveau = :niveau)
              and (:categorieId is null or c.id = :categorieId)
              and (:statut is null or a.statut = :statut)
              and (:prixMax is null or a.prix <= :prixMax)
              and (:motCle is null
                   or lower(l.titre) like lower(concat('%', :motCle, '%'))
                   or lower(l.auteur) like lower(concat('%', :motCle, '%')))
            order by a.datePublication desc
            """)
    List<Annonce> rechercher(@Param("niveau") NiveauScolaire niveau,
                             @Param("categorieId") Long categorieId,
                             @Param("statut") StatutAnnonce statut,
                             @Param("prixMax") BigDecimal prixMax,
                             @Param("motCle") String motCle);
}
