package tn.esprit.marketplace1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.marketplace1.entity.Reservation;
import tn.esprit.marketplace1.entity.enums.StatutReservation;

import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByAnnonceIdOrderByDateReservationDesc(Long annonceId);

    List<Reservation> findByAcheteurIdOrderByDateReservationDesc(Long acheteurId);

    List<Reservation> findByAnnonceIdAndStatut(Long annonceId, StatutReservation statut);

    boolean existsByAnnonceIdAndAcheteurIdAndStatutIn(Long annonceId, Long acheteurId,
                                                      Collection<StatutReservation> statuts);
}
