package fr.glia.technoweb.tp.recherche;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

// chaque méthode n'agit que pour l'utilisateur connecté (paramètre username)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RechercheService {

    private final RechercheSauvegardeeRepository rechercheRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public RechercheSauvegardee sauvegarder(String username, String nom, CriteresRecherche criteres) {
        Utilisateur proprietaire = utilisateurRepository.findByUsername(username).orElseThrow();
        return rechercheRepository.save(new RechercheSauvegardee(proprietaire, nom, criteres));
    }

    @PreAuthorize("authentication.name == #username")
    public List<RechercheSauvegardee> lister(String username) {
        return rechercheRepository.findByProprietaireUsernameOrderByDateCreationDescIdDesc(username);
    }

    // la recherche, seulement si l'utilisateur en est le propriétaire (sinon 403)
    @PreAuthorize("authentication.name == #username")
    public RechercheSauvegardee trouverPourProprietaire(String username, Long id) {
        RechercheSauvegardee recherche = rechercheRepository.findDetailById(id)
                .orElseThrow(() -> new RechercheIntrouvableException(id));
        if (!recherche.getProprietaire().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul le propriétaire peut gérer la recherche " + id);
        }
        return recherche;
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public RechercheSauvegardee basculerNotifications(String username, Long id) {
        RechercheSauvegardee recherche = trouverPourProprietaire(username, id);
        // modification suivie par JPA : enregistrée à la fin de la transaction
        recherche.basculerNotifications();
        return recherche;
    }

    // valeur imposée (API) plutôt que basculée (formulaire HTML) : rejouer la requête ne change rien
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public RechercheSauvegardee activerNotifications(String username, Long id, boolean actives) {
        RechercheSauvegardee recherche = trouverPourProprietaire(username, id);
        recherche.activerNotifications(actives);
        return recherche;
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public void supprimer(String username, Long id) {
        RechercheSauvegardee recherche = trouverPourProprietaire(username, id);
        // les notifications pointent vers la recherche : elles partent avec elle
        notificationRepository.deleteByRechercheId(id);
        rechercheRepository.delete(recherche);
    }
}
