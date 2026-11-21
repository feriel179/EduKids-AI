package tn.esprit.marketplace1.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.marketplace1.entity.Livre;
import tn.esprit.marketplace1.entity.enums.EtatLivre;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;


public final class LivreDto {

    private LivreDto() {
    }

    @Schema(name = "LivreRequest")
    public record Request(
            @Schema(example = "Mathématiques 5ème année")
            @NotBlank(message = "Le titre est obligatoire") @Size(max = 255) String titre,
            @Schema(example = "CNP") @Size(max = 255) String auteur,
            @Schema(example = "9789973000000") @Size(max = 20) String isbn,
            @NotNull(message = "Le niveau est obligatoire") NiveauScolaire niveau,
            @NotNull(message = "L'état est obligatoire") EtatLivre etat,
            @NotNull(message = "La catégorie est obligatoire") Long categorieId) {
    }

    @Schema(name = "LivreResponse")
    public record Response(Long id, String titre, String auteur, String isbn,
                           NiveauScolaire niveau, EtatLivre etat,
                           Long categorieId, String categorieNom) {
        public static Response from(Livre l) {
            return new Response(l.getId(), l.getTitre(), l.getAuteur(), l.getIsbn(),
                    l.getNiveau(), l.getEtat(),
                    l.getCategorie().getId(), l.getCategorie().getNom());
        }
    }
}
