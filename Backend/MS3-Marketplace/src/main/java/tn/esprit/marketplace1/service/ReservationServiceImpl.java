package tn.esprit.marketplace1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.marketplace1.dto.ReservationDto;
import tn.esprit.marketplace1.entity.Annonce;
import tn.esprit.marketplace1.entity.Reservation;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;
import tn.esprit.marketplace1.entity.enums.StatutReservation;
import tn.esprit.marketplace1.exception.BusinessException;
import tn.esprit.marketplace1.exception.ResourceNotFoundException;
import tn.esprit.marketplace1.repository.AnnonceRepository;
import tn.esprit.marketplace1.repository.ReservationRepository;

import java.util.EnumSet;
import java.util.List;

/**
 * Cycle de vie d'une réservation :
 * EN_ATTENTE --(vendeur confirme)--> CONFIRMEE --(remise du livre)--> FINALISEE
 *     |  \--(vendeur refuse)--> REFUSEE         \--(annulation)--> ANNULEE
 *     \--(acheteur annule)--> ANNULEE
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final AnnonceRepository annonceRepository;

    @Override
    public ReservationDto.Response reserver(ReservationDto.Request r) {
        Annonce a = annonceRepository.findById(r.annonceId())
                .orElseThrow(() -> new ResourceNotFoundException("Annonce", r.annonceId()));
        if (a.getStatut() != StatutAnnonce.DISPONIBLE) {
            throw new BusinessException("Cette annonce n'est plus disponible (statut : " + a.getStatut() + ")");
        }
        if (a.getVendeurId().equals(r.acheteurId())) {
            throw new BusinessException("Le vendeur ne peut pas réserver sa propre annonce");
        }
        if (reservationRepository.existsByAnnonceIdAndAcheteurIdAndStatutIn(a.getId(), r.acheteurId(),
                EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))) {
            throw new BusinessException("Vous avez déjà une réservation en cours pour cette annonce");
        }
        Reservation res = Reservation.builder()
                .acheteurId(r.acheteurId())
                .statut(StatutReservation.EN_ATTENTE)
                .annonce(a)
                .build();
        a.getReservations().add(res);
        return ReservationDto.Response.from(reservationRepository.save(res));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDto.Response findById(Long id) {
        return ReservationDto.Response.from(get(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto.Response> findByAnnonce(Long annonceId) {
        if (!annonceRepository.existsById(annonceId)) throw new ResourceNotFoundException("Annonce", annonceId);
        return reservationRepository.findByAnnonceIdOrderByDateReservationDesc(annonceId)
                .stream().map(ReservationDto.Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto.Response> findByAcheteur(Long acheteurId) {
        return reservationRepository.findByAcheteurIdOrderByDateReservationDesc(acheteurId)
                .stream().map(ReservationDto.Response::from).toList();
    }

    /** Le vendeur accepte : l'annonce passe RESERVEE et les autres demandes en attente sont refusées. */
    @Override
    public ReservationDto.Response confirmer(Long id) {
        Reservation res = get(id);
        verifierStatut(res, StatutReservation.EN_ATTENTE);
        Annonce a = res.getAnnonce();
        if (a.getStatut() != StatutAnnonce.DISPONIBLE) {
            throw new BusinessException("L'annonce n'est plus disponible");
        }
        res.setStatut(StatutReservation.CONFIRMEE);
        a.setStatut(StatutAnnonce.RESERVEE);
        reservationRepository.findByAnnonceIdAndStatut(a.getId(), StatutReservation.EN_ATTENTE).stream()
                .filter(autre -> !autre.getId().equals(res.getId()))
                .forEach(autre -> autre.setStatut(StatutReservation.REFUSEE));
        return ReservationDto.Response.from(res);
    }

    @Override
    public ReservationDto.Response refuser(Long id) {
        Reservation res = get(id);
        verifierStatut(res, StatutReservation.EN_ATTENTE);
        res.setStatut(StatutReservation.REFUSEE);
        return ReservationDto.Response.from(res);
    }

    /** Annulation (acheteur ou vendeur). Si elle était confirmée, l'annonce redevient DISPONIBLE. */
    @Override
    public ReservationDto.Response annuler(Long id) {
        Reservation res = get(id);
        if (res.getStatut() != StatutReservation.EN_ATTENTE && res.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Seule une réservation en attente ou confirmée peut être annulée");
        }
        if (res.getStatut() == StatutReservation.CONFIRMEE
                && res.getAnnonce().getStatut() == StatutAnnonce.RESERVEE) {
            res.getAnnonce().setStatut(StatutAnnonce.DISPONIBLE);
        }
        res.setStatut(StatutReservation.ANNULEE);
        return ReservationDto.Response.from(res);
    }

    /** Le livre a été remis et payé : réservation FINALISEE, annonce VENDUE. */
    @Override
    public ReservationDto.Response finaliser(Long id) {
        Reservation res = get(id);
        verifierStatut(res, StatutReservation.CONFIRMEE);
        res.setStatut(StatutReservation.FINALISEE);
        res.getAnnonce().setStatut(StatutAnnonce.VENDUE);
        return ReservationDto.Response.from(res);
    }

    private void verifierStatut(Reservation res, StatutReservation attendu) {
        if (res.getStatut() != attendu) {
            throw new BusinessException("Opération impossible : la réservation est " + res.getStatut()
                    + " (attendu : " + attendu + ")");
        }
    }

    private Reservation get(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }
}
