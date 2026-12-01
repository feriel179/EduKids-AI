package tn.esprit.nermineprojet.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nermineprojet.DTO.EvenementDTO;
import tn.esprit.nermineprojet.Entities.Evenement;
import tn.esprit.nermineprojet.Services.EvenementService;

import java.util.List;

@RestController
@RequestMapping("/api/evenements")
@RequiredArgsConstructor
@Tag(name = "Evenements", description = "Gestion des événements")
public class EvenementController {

    private final EvenementService evenementService;

    @Operation(
            summary = "Créer un événement",
            description = "Créer un nouvel événement"
    )
    @ApiResponse(responseCode = "200", description = "Événement créé")
    @PostMapping
    public Evenement createEvenement(@RequestBody EvenementDTO dto) {

        Evenement evenement = Evenement.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .type(dto.getType())
                .capacite(dto.getCapacite())
                .statut(dto.getStatut())
                .build();

        return evenementService.createEvenement(evenement);
    }

    @Operation(
            summary = "Récupérer un événement par ID",
            description = "Retourne un événement à partir de son identifiant"
    )
    @ApiResponse(responseCode = "200", description = "Événement trouvé")
    @ApiResponse(responseCode = "404", description = "Événement introuvable")
    @GetMapping("/{id}")
    public Evenement getEvenementById(@PathVariable Long id) {
        return evenementService.getEvenementById(id);
    }

    @Operation(
            summary = "Récupérer tous les événements",
            description = "Retourne la liste de tous les événements"
    )
    @ApiResponse(responseCode = "200", description = "Liste des événements récupérée")
    @GetMapping
    public List<Evenement> getAllEvenements() {
        return evenementService.getAllEvenements();
    }

    @Operation(
            summary = "Modifier un événement",
            description = "Modifier un événement existant"
    )
    @ApiResponse(responseCode = "200", description = "Événement modifié")
    @ApiResponse(responseCode = "404", description = "Événement introuvable")
    @PutMapping("/{id}")
    public Evenement updateEvenement(
            @PathVariable Long id,
            @RequestBody EvenementDTO dto) {

        Evenement evenement = Evenement.builder()
                .id(id)
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .type(dto.getType())
                .capacite(dto.getCapacite())
                .statut(dto.getStatut())
                .build();

        return evenementService.updateEvenement(evenement);
    }

    @Operation(
            summary = "Supprimer un événement",
            description = "Supprimer un événement à partir de son identifiant"
    )
    @ApiResponse(responseCode = "200", description = "Événement supprimé")
    @ApiResponse(responseCode = "404", description = "Événement introuvable")
    @DeleteMapping("/{id}")
    public Evenement deleteEvenement(@PathVariable Long id) {
        return evenementService.deleteEvenement(id);
    }
}
