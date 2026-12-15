package fr.glia.technoweb.tp.echange;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceIntrouvableException;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

// chaque méthode n'agit que pour l'utilisateur connecté (paramètre username)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FavoriService {

    static final int TAILLE_PAGE = 20;

    private final FavoriRepository favoriRepository;
    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public void ajouter(String username, Long annonceId) {
        Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(() -> new AnnonceIntrouvableException(annonceId));
        if (favoriRepository.existsByUtilisateurUsernameAndAnnonceId(username, annonceId)) {
            return;
        }
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username).orElseThrow();
        favoriRepository.save(new Favori(utilisateur, annonce));
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public void retirer(String username, Long annonceId) {
        favoriRepository.deleteByUtilisateurUsernameAndAnnonceId(username, annonceId);
    }

    @PreAuthorize("authentication.name == #username")
    public List<Annonce> lister(String username) {
        return favoriRepository.findByUtilisateurUsernameOrderByDateAjoutDescIdDesc(username).stream()
                .map(Favori::getAnnonce)
                .toList();
    }

    @PreAuthorize("authentication.name == #username")
    public Set<Long> idsDesAnnonces(String username) {
        return favoriRepository.idsAnnoncesDeUtilisateur(username);
    }

    @PreAuthorize("authentication.name == #username")
    public Page<Favori> favoris(String username, int page) {
        return favoriRepository.findByUtilisateurUsername(username, PageRequest.of(Math.max(page, 0), TAILLE_PAGE,
                Sort.by(Sort.Direction.DESC, "dateAjout", "id")));
    }

    @PreAuthorize("authentication.name == #username")
    public Favori trouver(String username, Long annonceId) {
        return favoriRepository.findByUtilisateurUsernameAndAnnonceId(username, annonceId)
                .orElseThrow(() -> new FavoriIntrouvableException(annonceId));
    }
}
