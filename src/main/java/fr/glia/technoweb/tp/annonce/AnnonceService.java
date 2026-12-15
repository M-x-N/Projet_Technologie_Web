package fr.glia.technoweb.tp.annonce;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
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
        return annonceRepository.findAll(AnnonceSpecifications.depuis(criteres), pageRecente(page));
    }

    // toutes les annonces de l'utilisateur, quel que soit leur statut
    @PreAuthorize("authentication.name == #username")
    public Page<Annonce> mesAnnonces(String username, int page) {
        return annonceRepository.findByAuteurUsername(username, pageRecente(page));
    }

    // plus récentes en premier, l'id départage les dates identiques
    private static PageRequest pageRecente(int page) {
        return PageRequest.of(Math.max(page, 0), TAILLE_PAGE, Sort.by(Sort.Direction.DESC, "datePublication", "id"));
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

    // seul l'auteur change le statut de son annonce ; DONNEE est définitif
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Annonce changerStatut(String username, Long id, StatutAnnonce statut) {
        Annonce annonce = trouver(id);
        if (!annonce.getAuteur().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul l'auteur peut changer le statut de l'annonce " + id);
        }
        // modification suivie par JPA : enregistrée à la fin de la transaction
        annonce.changerStatut(statut);
        return annonce;
    }
}
