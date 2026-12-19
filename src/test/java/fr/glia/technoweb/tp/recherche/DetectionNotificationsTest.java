package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.AnnonceService;
import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.FormulaireAnnonce;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@WithMockUser(username = "bob")   // par défaut, c'est bob qui publie
class DetectionNotificationsTest {

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private RechercheService rechercheService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private RechercheSauvegardee velosALyon;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velosALyon = rechercheRepository.save(new RechercheSauvegardee(alice, "Velos a Lyon",
                new CriteresRecherche(null, "velo", "Lyon", null, null, null)));
    }

    // dans l'ordre des clés étrangères : les notifications pointent vers tout le reste
    @AfterEach
    void nettoyer() {
        notificationRepository.deleteAll();
        rechercheRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // formulaire de publication valide, dans la ville donnée, avec le mot-clé "velo"
    private static FormulaireAnnonce velo(String ville) {
        FormulaireAnnonce formulaire = new FormulaireAnnonce();
        formulaire.setTitre("Velo rouge");
        formulaire.setDescription("Velo en bon etat.");
        formulaire.setEtat(Etat.BON_ETAT);
        formulaire.setVille(ville);
        formulaire.setRegion("Une region");
        formulaire.setModesRemise(Set.of(ModeRemise.MAIN_PROPRE));
        formulaire.setMotsCles("velo, rouge");
        return formulaire;
    }

    @Test
    void uneAnnonceCorrespondanteNotifieLeProprietaire() {
        Annonce publiee = annonceService.publier("bob", velo("Lyon"));

        List<Notification> notifications =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");

        assertThat(notifications).hasSize(1);
        Notification notification = notifications.get(0);

        assertThat(notification.isLue()).isFalse();
        assertThat(notification.getAnnonce().getId()).isEqualTo(publiee.getId());
        assertThat(notification.getRecherche().getNom()).isEqualTo("Velos a Lyon");
    }

    @Test
    void uneAnnonceQuiNeCorrespondPasNeNotifiePas() {
        annonceService.publier("bob", velo("Marseille"));

        List<Notification> notifications =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");

        assertThat(notifications.isEmpty()).isTrue();
    }

    @Test
    void uneRechercheDesactiveeNeNotifiePas() {
        velosALyon.basculerNotifications();
        rechercheRepository.save(velosALyon);

        annonceService.publier("bob", velo("Marseille"));

        List<Notification> notifications =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");

        assertThat(notifications.isEmpty()).isTrue();

    }

    @Test
    @WithMockUser(username = "alice")
    void onNEstPasNotifieDeSaPropreAnnonce() {
        annonceService.publier("alice", velo("Lyon"));

        List<Notification> notifications =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");

        assertThat(notifications.isEmpty()).isTrue();
    }

    @Test
    void supprimerLAnnonceSupprimeSesNotifications() {
        // on garde l'annonce publiée dans une variable (la ligne "Long id = ..." disparaît)
        Annonce publiee = annonceService.publier("bob", velo("Lyon"));

        List<Notification> avantSuppression =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");
        assertThat(avantSuppression).hasSize(1);

        // l'id de L'ANNONCE, pas celui de la recherche
        annonceService.supprimer("bob", publiee.getId());

        List<Notification> apresSuppression =
                notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc("alice");
        assertThat(apresSuppression).isEmpty();
        assertThat(annonceRepository.existsById(publiee.getId())).isFalse();
    }

    @Test
    @WithMockUser(username = "alice")
    void supprimerLaRechercheSupprimeSesNotifications() {
        Utilisateur bob = utilisateurRepository.findByUsername("bob").orElseThrow();
        Annonce annonce = annonceRepository.save(new Annonce(bob, "Velo", "Velo rouge", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Une region", "France"), Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
        notificationRepository.save(new Notification(velosALyon, annonce));

        rechercheService.supprimer("alice", velosALyon.getId());

        assertThat(notificationRepository.count()).isEqualTo(0);
        assertThat(rechercheRepository.existsById(velosALyon.getId())).isFalse();
    }
}
