package tn.esprit.marketplace1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.marketplace1.entity.Livre;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;

import java.util.List;

public interface LivreRepository extends JpaRepository<Livre, Long> {

    boolean existsByCategorieId(Long categorieId);

    @Query("""
            select l from Livre l
            where (:niveau is null or l.niveau = :niveau)
              and (:categorieId is null or l.categorie.id = :categorieId)
            order by l.titre
            """)
    List<Livre> rechercher(@Param("niveau") NiveauScolaire niveau,
                           @Param("categorieId") Long categorieId);
}
