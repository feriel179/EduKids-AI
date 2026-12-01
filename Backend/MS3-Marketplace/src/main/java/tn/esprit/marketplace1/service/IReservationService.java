package tn.esprit.marketplace1.service;

import tn.esprit.marketplace1.dto.ReservationDto;

import java.util.List;

public interface IReservationService {
    ReservationDto.Response reserver(ReservationDto.Request request);
    ReservationDto.Response findById(Long id);
    List<ReservationDto.Response> findByAnnonce(Long annonceId);
    List<ReservationDto.Response> findByAcheteur(Long acheteurId);
    ReservationDto.Response confirmer(Long id);
    ReservationDto.Response refuser(Long id);
    ReservationDto.Response annuler(Long id);
    ReservationDto.Response finaliser(Long id);
}
