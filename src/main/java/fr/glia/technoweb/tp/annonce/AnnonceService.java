package fr.glia.technoweb.tp.annonce;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnonceService {

    static final int TAILLE_PAGE = 20;

    private final AnnonceRepository annonceRepository;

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
}
