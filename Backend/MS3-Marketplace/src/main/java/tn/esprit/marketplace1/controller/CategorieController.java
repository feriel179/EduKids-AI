package tn.esprit.marketplace1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.marketplace1.dto.CategorieDto;
import tn.esprit.marketplace1.service.ICategorieService;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "1. Catégories", description = "Matières scolaires (Mathématiques, Français, Arabe...)")
public class CategorieController {

    private final ICategorieService service;

    @GetMapping
    @Operation(summary = "Lister toutes les catégories")
    public List<CategorieDto.Response> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une catégorie")
    public CategorieDto.Response findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une catégorie")
    public CategorieDto.Response create(@Valid @RequestBody CategorieDto.Request request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une catégorie")
    public CategorieDto.Response update(@PathVariable Long id, @Valid @RequestBody CategorieDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une catégorie (refusé si des livres y sont rattachés)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
