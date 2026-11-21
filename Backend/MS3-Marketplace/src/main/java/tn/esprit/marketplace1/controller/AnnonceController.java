package tn.esprit.marketplace1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.marketplace1.dto.AnnonceDto;
import tn.esprit.marketplace1.dto.PhotoAnnonceDto;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;
import tn.esprit.marketplace1.service.IAnnonceService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
@Tag(name = "3. Annonces", description = "Publication, gestion et recherche des annonces + photos")
public class AnnonceController {

    private final IAnnonceService service;

    @GetMapping
    @Operation(summary = "Rechercher des annonces",
            description = "Tous les filtres sont optionnels. Sans filtre : toutes les annonces.")
    public List<AnnonceDto.Response> rechercher(
            @RequestParam(required = false) NiveauScolaire niveau,
            @Parameter(description = "ID de la catégorie (matière)") @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) StatutAnnonce statut,
            @RequestParam(required = false) BigDecimal prixMax,
            @Parameter(description = "Recherche dans le titre et l'auteur") @RequestParam(required = false) String motCle) {
        return service.rechercher(niveau, categorieId, statut, prixMax, motCle);
    }

    @GetMapping("/vendeur/{vendeurId}")
    @Operation(summary = "Mes annonces (annonces d'un vendeur)")
    public List<AnnonceDto.Response> findByVendeur(@PathVariable Long vendeurId) {
        return service.findByVendeur(vendeurId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une annonce")
    public AnnonceDto.Response findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Publier une annonce (statut DISPONIBLE)")
    public AnnonceDto.Response publier(@Valid @RequestBody AnnonceDto.Request request) {
        return service.publier(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier le prix / la description d'une annonce")
    public AnnonceDto.Response update(@PathVariable Long id, @Valid @RequestBody AnnonceDto.UpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut d'une annonce (ex : ARCHIVEE, VENDUE)")
    public AnnonceDto.Response changerStatut(@PathVariable Long id,
                                             @Valid @RequestBody AnnonceDto.StatutRequest request) {
        return service.changerStatut(id, request.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une annonce (et ses photos / réservations)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ---------------- Photos ----------------

    @GetMapping("/{id}/photos")
    @Operation(summary = "Photos d'une annonce")
    public List<PhotoAnnonceDto.Response> getPhotos(@PathVariable Long id) {
        return service.getPhotos(id);
    }

    @PostMapping("/{id}/photos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une photo (URL) à une annonce - max 5")
    public PhotoAnnonceDto.Response ajouterPhoto(@PathVariable Long id,
                                                 @Valid @RequestBody PhotoAnnonceDto.Request request) {
        return service.ajouterPhoto(id, request);
    }

    @DeleteMapping("/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une photo")
    public void supprimerPhoto(@PathVariable Long photoId) {
        service.supprimerPhoto(photoId);
    }
}
