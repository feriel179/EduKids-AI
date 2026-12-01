package tn.esprit.marketplace1.service;

import tn.esprit.marketplace1.dto.AnnonceDto;
import tn.esprit.marketplace1.dto.PhotoAnnonceDto;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;

import java.math.BigDecimal;
import java.util.List;

public interface IAnnonceService {
    List<AnnonceDto.Response> rechercher(NiveauScolaire niveau, Long categorieId, StatutAnnonce statut,
                                         BigDecimal prixMax, String motCle);
    List<AnnonceDto.Response> findByVendeur(Long vendeurId);
    AnnonceDto.Response findById(Long id);
    AnnonceDto.Response publier(AnnonceDto.Request request);
    AnnonceDto.Response update(Long id, AnnonceDto.UpdateRequest request);
    AnnonceDto.Response changerStatut(Long id, StatutAnnonce statut);
    void delete(Long id);

    // Photos
    List<PhotoAnnonceDto.Response> getPhotos(Long annonceId);
    PhotoAnnonceDto.Response ajouterPhoto(Long annonceId, PhotoAnnonceDto.Request request);
    void supprimerPhoto(Long photoId);
}
