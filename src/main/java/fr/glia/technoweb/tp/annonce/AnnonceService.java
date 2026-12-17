package fr.glia.technoweb.tp.annonce;

import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher evenements;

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
        Annonce annonce = annonceRepository.save(formulaire.versAnnonce(auteur));
        // les recherches sauvegardées réagissent ici (notifications)
        evenements.publishEvent(new PublicationAnnonce(annonce.getId(), username));
        return annonce;
    }

    // l'annonce répond-elle à ces critères ? même requête que la recherche, restreinte à une annonce
    public boolean correspond(Long id, CriteresRecherche criteres) {
        return annonceRepository.exists(AnnonceSpecifications.depuis(criteres)
                .and((annonce, requete, cb) -> cb.equal(annonce.get("id"), id)));
    }

    // l'annonce, seulement si l'utilisateur en est l'auteur (sinon 403)
    @PreAuthorize("authentication.name == #username")
    public Annonce trouverPourAuteur(String username, Long id) {
        Annonce annonce = trouver(id);
        if (!annonce.getAuteur().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul l'auteur peut gérer l'annonce " + id);
        }
        return annonce;
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Annonce modifier(String username, Long id, FormulaireAnnonce formulaire) {
        Annonce annonce = trouverPourAuteur(username, id);
        // modification suivie par JPA : enregistrée à la fin de la transaction
        formulaire.appliquerA(annonce);
        return annonce;
    }

    // un module qui dépend de l'annonce peut refuser la suppression (AnnonceNonSupprimableException) :
    // l'exception annule alors toute la transaction
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public void supprimer(String username, Long id) {
        Annonce annonce = trouverPourAuteur(username, id);
        evenements.publishEvent(new SuppressionAnnonce(id));
        annonceRepository.delete(annonce);
    }

    // seul l'auteur change le statut de son annonce ; DONNEE est définitif
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Annonce changerStatut(String username, Long id, StatutAnnonce statut) {
        Annonce annonce = trouverPourAuteur(username, id);
        annonce.changerStatut(statut);
        return annonce;
    }
}
