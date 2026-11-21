package tn.esprit.marketplace1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.marketplace1.entity.Categorie;


public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);
}
