package tn.esprit.marketplace1.service;

import tn.esprit.marketplace1.dto.CategorieDto;

import java.util.List;

public interface ICategorieService {
    List<CategorieDto.Response> findAll();
    CategorieDto.Response findById(Long id);
    CategorieDto.Response create(CategorieDto.Request request);
    CategorieDto.Response update(Long id, CategorieDto.Request request);
    void delete(Long id);
}
