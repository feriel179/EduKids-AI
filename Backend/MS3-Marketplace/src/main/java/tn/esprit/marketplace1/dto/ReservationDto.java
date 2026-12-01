package tn.esprit.marketplace1.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import tn.esprit.marketplace1.entity.Reservation;
import tn.esprit.marketplace1.entity.enums.StatutReservation;

import java.time.LocalDateTime;

public final class ReservationDto {

    private ReservationDto() {
    }

    @Schema(name = "ReservationRequest")
    public record Request(
            @NotNull(message = "L'annonce est obligatoire") Long annonceId,
            @Schema(description = "ID Keycloak de l'acheteur (parent)", example = "2")
            @NotNull(message = "L'acheteur est obligatoire") Long acheteurId) {
    }

    @Schema(name = "ReservationResponse")
    public record Response(Long id, Long acheteurId, StatutReservation statut,
                           LocalDateTime dateReservation,
                           Long annonceId, String titreLivre, java.math.BigDecimal prix,
                           Long vendeurId) {
        public static Response from(Reservation r) {
            var a = r.getAnnonce();
            return new Response(r.getId(), r.getAcheteurId(), r.getStatut(), r.getDateReservation(),
                    a.getId(), a.getLivre().getTitre(), a.getPrix(), a.getVendeurId());
        }
    }
}
