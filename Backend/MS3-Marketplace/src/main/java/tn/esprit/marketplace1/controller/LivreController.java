package tn.esprit.marketplace1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.marketplace1.dto.LivreDto;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.service.ILivreService;

import java.util.List;

@RestController
@RequestMapping("/api/livres")
@RequiredArgsConstructor
@Tag(name = "2. Livres", description = "Livres scolaires mis en vente")
public class LivreController {

    private final ILivreService service;

    @GetMapping
    @Operation(summary = "Lister / filtrer les livres par niveau et catégorie")
    public List<LivreDto.Response> rechercher(@RequestParam(required = false) NiveauScolaire niveau,
                                              @RequestParam(required = false) Long categorieId) {
        return service.rechercher(niveau, categorieId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un livre")
    public LivreDto.Response findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un livre")
    public LivreDto.Response create(@Valid @RequestBody LivreDto.Request request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un livre")
    public LivreDto.Response update(@PathVariable Long id, @Valid @RequestBody LivreDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un livre (refusé s'il est utilisé dans une annonce)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
