package tn.esprit.marketplace1.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.marketplace1.entity.Annonce;
import tn.esprit.marketplace1.entity.Categorie;
import tn.esprit.marketplace1.entity.Livre;
import tn.esprit.marketplace1.entity.PhotoAnnonce;
import tn.esprit.marketplace1.entity.enums.EtatLivre;
import tn.esprit.marketplace1.entity.enums.NiveauScolaire;
import tn.esprit.marketplace1.entity.enums.StatutAnnonce;
import tn.esprit.marketplace1.repository.AnnonceRepository;
import tn.esprit.marketplace1.repository.CategorieRepository;
import tn.esprit.marketplace1.repository.LivreRepository;

import java.math.BigDecimal;
import java.util.List;

/** Insère des données de démo si la base est vide (désactivable : marketplace.seed-data=false). */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "marketplace.seed-data", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    /** Vendeur fictif utilisé pour la démo (remplacé par l'ID Keycloak en production). */
    public static final Long VENDEUR_DEMO = 1L;

    private final CategorieRepository categorieRepository;
    private final LivreRepository livreRepository;
    private final AnnonceRepository annonceRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (categorieRepository.count() > 0) return;

        List<Categorie> categories = categorieRepository.saveAll(List.of(
                cat("Mathématiques", "Manuels et cahiers d'exercices de mathématiques"),
                cat("Français", "Lecture, grammaire, conjugaison"),
                cat("Arabe", "Manuels de langue arabe"),
                cat("Anglais", "Manuels d'anglais"),
                cat("Éveil scientifique", "Sciences et découverte du monde"),
                cat("Éducation islamique", "Manuels d'éducation islamique")));

        Livre livre = livreRepository.save(Livre.builder()
                .titre("Mathématiques 5ème année primaire")
                .auteur("CNP")
                .niveau(NiveauScolaire.CINQUIEME_ANNEE)
                .etat(EtatLivre.TRES_BON)
                .categorie(categories.get(0))
                .build());

        Annonce annonce = Annonce.builder()
                .livre(livre)
                .vendeurId(VENDEUR_DEMO)
                .prix(new BigDecimal("8.50"))
                .description("Livre d'occasion utilisé une année, très bon état.")
                .statut(StatutAnnonce.DISPONIBLE)
                .build();
        annonce.getPhotos().add(PhotoAnnonce.builder()
                .url("https://placehold.co/600x800?text=Maths+5eme").ordre(1).annonce(annonce).build());
        annonceRepository.save(annonce);

        log.info("Données de démo Marketplace insérées ({} catégories, 1 livre, 1 annonce)", categories.size());
    }

    private static Categorie cat(String nom, String description) {
        return Categorie.builder().nom(nom).description(description).build();
    }
}
