package fr.glia.technoweb.tp.annonce;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnonceService {

    static final int TAILLE_PAGE = 20;

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;

    public Page<Annonce> lister(int page) {
        return rechercher(CriteresRecherche.aucun(), page);
    }

    public Page<Annonce> rechercher(CriteresRecherche criteres, int page) {
        // plus récentes en premier, l'id départage les dates identiques
        PageRequest requete = PageRequest.of(Math.max(page, 0), TAILLE_PAGE,
                Sort.by(Sort.Direction.DESC, "datePublication", "id"));
        return annonceRepository.findAll(AnnonceSpecifications.depuis(criteres), requete);
    }

    public Annonce trouver(Long id) {
        return annonceRepository.findDetailById(id)
                .orElseThrow(() -> new AnnonceIntrouvableException(id));
    }

    // l'auteur est l'utilisateur connecté, jamais une donnée du formulaire
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Annonce publier(String username, FormulaireAnnonce formulaire) {
        Utilisateur auteur = utilisateurRepository.findByUsername(username).orElseThrow();
        return annonceRepository.save(formulaire.versAnnonce(auteur));
    }
}
