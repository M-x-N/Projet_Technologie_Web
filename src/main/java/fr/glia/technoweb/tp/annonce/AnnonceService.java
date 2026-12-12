package fr.glia.technoweb.tp.annonce;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/**
 * Règles métier des annonces, partagées par les représentations HTML et HAL.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnonceService {

    static final int TAILLE_PAGE = 20;

    private final AnnonceRepository annonceRepository;

    /** Annonces les plus récentes d'abord (l'id départage les dates égales). */
    public Page<Annonce> lister(int page) {
        PageRequest requete = PageRequest.of(Math.max(page, 0), TAILLE_PAGE,
                Sort.by(Sort.Direction.DESC, "datePublication", "id"));
        return annonceRepository.findAll(requete);
    }

    /** Annonce complète (mots-clés et modes de remise chargés). */
    public Annonce trouver(Long id) {
        return annonceRepository.findDetailById(id)
                .orElseThrow(() -> new AnnonceIntrouvableException(id));
    }
}
