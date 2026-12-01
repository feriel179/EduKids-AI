package tn.esprit.marketplace1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.marketplace1.dto.CategorieDto;
import tn.esprit.marketplace1.entity.Categorie;
import tn.esprit.marketplace1.exception.BusinessException;
import tn.esprit.marketplace1.exception.ResourceNotFoundException;
import tn.esprit.marketplace1.repository.CategorieRepository;
import tn.esprit.marketplace1.repository.LivreRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategorieServiceImpl implements ICategorieService {

    private final CategorieRepository categorieRepository;
    private final LivreRepository livreRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategorieDto.Response> findAll() {
        return categorieRepository.findAll(Sort.by("nom")).stream().map(CategorieDto.Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieDto.Response findById(Long id) {
        return CategorieDto.Response.from(get(id));
    }

    @Override
    public CategorieDto.Response create(CategorieDto.Request request) {
        if (categorieRepository.existsByNomIgnoreCase(request.nom())) {
            throw new BusinessException("Une catégorie nommée '" + request.nom() + "' existe déjà");
        }
        Categorie c = Categorie.builder().nom(request.nom().trim()).description(request.description()).build();
        return CategorieDto.Response.from(categorieRepository.save(c));
    }

    @Override
    public CategorieDto.Response update(Long id, CategorieDto.Request request) {
        Categorie c = get(id);
        if (categorieRepository.existsByNomIgnoreCaseAndIdNot(request.nom(), id)) {
            throw new BusinessException("Une catégorie nommée '" + request.nom() + "' existe déjà");
        }
        c.setNom(request.nom().trim());
        c.setDescription(request.description());
        return CategorieDto.Response.from(c);
    }

    @Override
    public void delete(Long id) {
        Categorie c = get(id);
        if (livreRepository.existsByCategorieId(id)) {
            throw new BusinessException("Impossible de supprimer : des livres sont rattachés à cette catégorie");
        }
        categorieRepository.delete(c);
    }

    private Categorie get(Long id) {
        return categorieRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }
}
