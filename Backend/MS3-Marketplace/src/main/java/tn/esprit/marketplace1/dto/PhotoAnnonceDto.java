package tn.esprit.marketplace1.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.esprit.marketplace1.entity.PhotoAnnonce;


public final class PhotoAnnonceDto {

    private PhotoAnnonceDto() {
    }

    @Schema(name = "PhotoAnnonceRequest")
    public record Request(
            @Schema(example = "https://exemple.com/photos/livre-maths.jpg")
            @NotBlank(message = "L'URL est obligatoire") @Size(max = 1000) String url,
            @Schema(description = "Position de la photo (si absent : ajoutée à la fin)", example = "1")
            @Min(1) Integer ordre) {
    }

    @Schema(name = "PhotoAnnonceResponse")
    public record Response(Long id, String url, Integer ordre) {
        public static Response from(PhotoAnnonce p) {
            return new Response(p.getId(), p.getUrl(), p.getOrdre());
        }
    }
}
