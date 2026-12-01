package tn.esprit.marketplace1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.marketplace1.entity.PhotoAnnonce;

import java.util.List;

public interface PhotoAnnonceRepository extends JpaRepository<PhotoAnnonce, Long> {

    List<PhotoAnnonce> findByAnnonceIdOrderByOrdreAsc(Long annonceId);

    long countByAnnonceId(Long annonceId);
}
