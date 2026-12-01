package tn.esprit.marketplace1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.marketplace1.dto.LivreDto;
import tn.esprit.marketplace1.entity.Categorie;
import tn.esprit.marketplace1.entity.Livre;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.exception.BusinessException;
import tn.esprit.marketplace1.exception.ResourceNotFoundException;
import tn.esprit.marketplace1.repository.AnnonceRepository;
import tn.esprit.marketplace1.repository.CategorieRepository;
import tn.esprit.marketplace1.repository.LivreRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LivreServiceImpl implements ILivreService {

    private final LivreRepository livreRepository;
    private final CategorieRepository categorieRepository;
    private final AnnonceRepository annonceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LivreDto.Response> rechercher(NiveauScolaire niveau, Long categorieId) {
        return livreRepository.rechercher(niveau, categorieId).stream().map(LivreDto.Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LivreDto.Response findById(Long id) {
        return LivreDto.Response.from(get(id));
    }

    @Override
    public LivreDto.Response create(LivreDto.Request r) {
        Livre l = new Livre();
        apply(l, r);
        return LivreDto.Response.from(livreRepository.save(l));
    }

    @Override
    public LivreDto.Response update(Long id, LivreDto.Request r) {
        Livre l = get(id);
        apply(l, r);
        return LivreDto.Response.from(l);
    }

    @Override
    public void delete(Long id) {
        Livre l = get(id);
        if (annonceRepository.existsByLivreId(id)) {
            throw new BusinessException("Impossible de supprimer : ce livre est utilisé dans une annonce");
        }
        livreRepository.delete(l);
    }

    private void apply(Livre l, LivreDto.Request r) {
        Categorie c = categorieRepository.findById(r.categorieId())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", r.categorieId()));
        l.setTitre(r.titre().trim());
        l.setAuteur(r.auteur());
        l.setIsbn(r.isbn());
        l.setNiveau(r.niveau());
        l.setEtat(r.etat());
        l.setCategorie(c);
    }

    private Livre get(Long id) {
        return livreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Livre", id));
    }
}
