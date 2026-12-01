package tn.esprit.marketplace1.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.esprit.marketplace1.entity.Categorie;


public final class CategorieDto {

    private CategorieDto() {
    }

    @Schema(name = "CategorieRequest")
    public record Request(
            @Schema(example = "Mathématiques")
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
            @Schema(example = "Livres et cahiers de mathématiques")
            @Size(max = 500) String description) {
    }

    @Schema(name = "CategorieResponse")
    public record Response(Long id, String nom, String description) {
        public static Response from(Categorie c) {
            return new Response(c.getId(), c.getNom(), c.getDescription());
        }
    }
}
