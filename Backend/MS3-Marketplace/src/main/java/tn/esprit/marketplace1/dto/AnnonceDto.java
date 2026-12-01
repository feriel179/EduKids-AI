package tn.esprit.marketplace1.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import tn.esprit.marketplace1.entity.Annonce;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class AnnonceDto {

    private AnnonceDto() {
    }

    @Schema(name = "AnnonceRequest")
    public record Request(
            @NotNull(message = "Le livre est obligatoire") Long livreId,
            @Schema(description = "ID Keycloak du vendeur", example = "1")
            @NotNull(message = "Le vendeur est obligatoire") Long vendeurId,
            @Schema(example = "12.500")
            @NotNull(message = "Le prix est obligatoire")
            @DecimalMin(value = "0.0", message = "Le prix doit être positif")
            @Digits(integer = 8, fraction = 2) BigDecimal prix,
            @Schema(example = "Livre en très bon état, quelques annotations au crayon.")
            String description) {
    }

    @Schema(name = "AnnonceUpdateRequest")
    public record UpdateRequest(
            @NotNull(message = "Le prix est obligatoire")
            @DecimalMin(value = "0.0", message = "Le prix doit être positif")
            @Digits(integer = 8, fraction = 2) BigDecimal prix,
            String description) {
    }

    @Schema(name = "AnnonceStatutRequest")
    public record StatutRequest(@NotNull(message = "Le statut est obligatoire") StatutAnnonce statut) {
    }

    @Schema(name = "AnnonceResponse")
    public record Response(Long id, Long vendeurId, BigDecimal prix, String description,
                           StatutAnnonce statut, LocalDateTime datePublication,
                           LivreDto.Response livre,
                           List<PhotoAnnonceDto.Response> photos,
                           int nombreReservations) {
        public static Response from(Annonce a) {
            return new Response(a.getId(), a.getVendeurId(), a.getPrix(), a.getDescription(),
                    a.getStatut(), a.getDatePublication(),
                    LivreDto.Response.from(a.getLivre()),
                    a.getPhotos().stream().map(PhotoAnnonceDto.Response::from).toList(),
                    a.getReservations().size());
        }
    }
}
