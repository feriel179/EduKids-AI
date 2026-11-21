package tn.esprit.marketplace1.service;

import tn.esprit.marketplace1.dto.LivreDto;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;

import java.util.List;

public interface ILivreService {
    List<LivreDto.Response> rechercher(NiveauScolaire niveau, Long categorieId);
    LivreDto.Response findById(Long id);
    LivreDto.Response create(LivreDto.Request request);
    LivreDto.Response update(Long id, LivreDto.Request request);
    void delete(Long id);
}
