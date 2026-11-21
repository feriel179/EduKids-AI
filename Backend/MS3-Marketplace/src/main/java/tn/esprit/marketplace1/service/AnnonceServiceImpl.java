package tn.esprit.marketplace1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.marketplace1.dto.AnnonceDto;
import tn.esprit.marketplace1.dto.PhotoAnnonceDto;
import tn.esprit.marketplace1.entity.Annonce;
import tn.esprit.marketplace1.entity.Livre;
import tn.esprit.marketplace1.entity.PhotoAnnonce;
import tn.esprit.marketplace1.entity.Reservation;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;
import tn.esprit.marketplace1.entity.enums.StatutReservation;
import tn.esprit.marketplace1.exception.BusinessException;
import tn.esprit.marketplace1.exception.ResourceNotFoundException;
import tn.esprit.marketplace1.repository.AnnonceRepository;
import tn.esprit.marketplace1.repository.LivreRepository;
import tn.esprit.marketplace1.repository.PhotoAnnonceRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AnnonceServiceImpl implements IAnnonceService {

    private static final int MAX_PHOTOS = 5;

    private final AnnonceRepository annonceRepository;
    private final LivreRepository livreRepository;
    private final PhotoAnnonceRepository photoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AnnonceDto.Response> rechercher(NiveauScolaire niveau, Long categorieId, StatutAnnonce statut,
                                                BigDecimal prixMax, String motCle) {
        String mc = (motCle == null || motCle.isBlank()) ? null : motCle.trim();
        return annonceRepository.rechercher(niveau, categorieId, statut, prixMax, mc)
                .stream().map(AnnonceDto.Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnonceDto.Response> findByVendeur(Long vendeurId) {
        return annonceRepository.findByVendeurIdOrderByDatePublicationDesc(vendeurId)
                .stream().map(AnnonceDto.Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AnnonceDto.Response findById(Long id) {
        return AnnonceDto.Response.from(get(id));
    }

    @Override
    public AnnonceDto.Response publier(AnnonceDto.Request r) {
        Livre livre = livreRepository.findById(r.livreId())
                .orElseThrow(() -> new ResourceNotFoundException("Livre", r.livreId()));
        Annonce a = Annonce.builder()
                .livre(livre)
                .vendeurId(r.vendeurId())
                .prix(r.prix())
                .description(r.description())
                .statut(StatutAnnonce.DISPONIBLE)
                .build();
        return AnnonceDto.Response.from(annonceRepository.save(a));
    }

    @Override
    public AnnonceDto.Response update(Long id, AnnonceDto.UpdateRequest r) {
        Annonce a = get(id);
        if (a.getStatut() == StatutAnnonce.VENDUE) {
            throw new BusinessException("Une annonce vendue ne peut plus être modifiée");
        }
        a.setPrix(r.prix());
        a.setDescription(r.description());
        return AnnonceDto.Response.from(a);
    }

    @Override
    public AnnonceDto.Response changerStatut(Long id, StatutAnnonce nouveau) {
        Annonce a = get(id);
        if (a.getStatut() == StatutAnnonce.VENDUE) {
            throw new BusinessException("Une annonce vendue ne peut plus changer de statut");
        }
        // Si l'annonce est retirée ou vendue directement, les réservations en attente sont refusées
        if (nouveau == StatutAnnonce.ARCHIVEE || nouveau == StatutAnnonce.VENDUE) {
            for (Reservation res : a.getReservations()) {
                if (res.getStatut() == StatutReservation.EN_ATTENTE) {
                    res.setStatut(StatutReservation.REFUSEE);
                }
            }
        }
        a.setStatut(nouveau);
        return AnnonceDto.Response.from(a);
    }

    @Override
    public void delete(Long id) {
        Annonce a = get(id);
        boolean reservationActive = a.getReservations().stream()
                .anyMatch(r -> r.getStatut() == StatutReservation.CONFIRMEE);
        if (reservationActive) {
            throw new BusinessException("Impossible de supprimer : une réservation est confirmée sur cette annonce");
        }
        annonceRepository.delete(a);
    }

    // ---------------- Photos ----------------

    @Override
    @Transactional(readOnly = true)
    public List<PhotoAnnonceDto.Response> getPhotos(Long annonceId) {
        get(annonceId);
        return photoRepository.findByAnnonceIdOrderByOrdreAsc(annonceId)
                .stream().map(PhotoAnnonceDto.Response::from).toList();
    }

    @Override
    public PhotoAnnonceDto.Response ajouterPhoto(Long annonceId, PhotoAnnonceDto.Request r) {
        Annonce a = get(annonceId);
        int nb = a.getPhotos().size();
        if (nb >= MAX_PHOTOS) {
            throw new BusinessException("Une annonce ne peut pas avoir plus de " + MAX_PHOTOS + " photos");
        }
        PhotoAnnonce p = PhotoAnnonce.builder()
                .url(r.url().trim())
                .ordre(r.ordre() != null ? r.ordre() : nb + 1)
                .annonce(a)
                .build();
        a.getPhotos().add(p);
        return PhotoAnnonceDto.Response.from(photoRepository.save(p));
    }

    @Override
    public void supprimerPhoto(Long photoId) {
        PhotoAnnonce p = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));
        p.getAnnonce().getPhotos().remove(p); // orphanRemoval supprime la ligne
    }

    private Annonce get(Long id) {
        return annonceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Annonce", id));
    }
}
