package tn.esprit.marketplace1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.marketplace1.dto.ReservationDto;
import tn.esprit.marketplace1.service.IReservationService;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "4. Réservations", description = "Réservation de livres d'occasion par les parents")
public class ReservationController {

    private final IReservationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Réserver une annonce (bouton « Acheter le livre »)")
    public ReservationDto.Response reserver(@Valid @RequestBody ReservationDto.Request request) {
        return service.reserver(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une réservation")
    public ReservationDto.Response findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/annonce/{annonceId}")
    @Operation(summary = "Réservations reçues sur une annonce (vue vendeur)")
    public List<ReservationDto.Response> findByAnnonce(@PathVariable Long annonceId) {
        return service.findByAnnonce(annonceId);
    }

    @GetMapping("/acheteur/{acheteurId}")
    @Operation(summary = "Mes réservations (vue acheteur)")
    public List<ReservationDto.Response> findByAcheteur(@PathVariable Long acheteurId) {
        return service.findByAcheteur(acheteurId);
    }

    @PatchMapping("/{id}/confirmer")
    @Operation(summary = "Vendeur : confirmer la réservation (annonce → RESERVEE)")
    public ReservationDto.Response confirmer(@PathVariable Long id) {
        return service.confirmer(id);
    }

    @PatchMapping("/{id}/refuser")
    @Operation(summary = "Vendeur : refuser une réservation en attente")
    public ReservationDto.Response refuser(@PathVariable Long id) {
        return service.refuser(id);
    }

    @PatchMapping("/{id}/annuler")
    @Operation(summary = "Annuler une réservation (annonce redevient DISPONIBLE si elle était confirmée)")
    public ReservationDto.Response annuler(@PathVariable Long id) {
        return service.annuler(id);
    }

    @PatchMapping("/{id}/finaliser")
    @Operation(summary = "Vente conclue : réservation FINALISEE, annonce → VENDUE")
    public ReservationDto.Response finaliser(@PathVariable Long id) {
        return service.finaliser(id);
    }
}
