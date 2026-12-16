package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@WithMockUser(username = "alice")
class RechercheServiceTest {

    @Autowired
    private RechercheService rechercheService;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur bob;
    private RechercheSauvegardee velosALyon;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        // créée directement en base : ne dépend pas du service testé
        velosALyon = rechercheRepository.save(new RechercheSauvegardee(alice, "Vélos à Lyon",
                new CriteresRecherche(null, "vélo", "Lyon", null, null, null)));
    }

    @AfterEach
    void nettoyer() {
        rechercheRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void sauvegarderNormaliseLesCriteres() {
        RechercheSauvegardee sauvegardee = rechercheService.sauvegarder("alice", "  Tables  ",
                new CriteresRecherche("  ", " TABLE ", " Paris ", "", Etat.BON_ETAT, null));

        RechercheSauvegardee relue = rechercheRepository.findById(sauvegardee.getId()).orElseThrow();

        assertThat(relue.getNom()).isEqualTo("Tables");
        assertThat(relue.criteresRecherche()).isEqualTo(new CriteresRecherche(null, "table", "Paris", null, Etat.BON_ETAT, null));
    }

    @Test
    void lesNotificationsSontActivesParDefaut() {
        RechercheSauvegardee sauvegardee = rechercheService.sauvegarder("alice", "Tout", CriteresRecherche.aucun());
        RechercheSauvegardee relue = rechercheRepository.findById(sauvegardee.getId()).orElseThrow();
        assertThat(relue.isNotificationsActives()).isTrue();
    }

    @Test
    void listerNeRenvoieQueSesRecherches() {
        rechercheRepository.save(new RechercheSauvegardee(bob, "Tables",
                new CriteresRecherche(null, "tables", "Paris", null, null, null)));

        List<RechercheSauvegardee> recherches = rechercheService.lister("alice");

        assertThat(recherches).extracting(RechercheSauvegardee::getNom).containsExactly("Vélos à Lyon");
    }

    @Test
    void basculerDesactivePuisReactive() {
        Long id = velosALyon.getId();

        rechercheService.basculerNotifications("alice", id);
        assertThat(rechercheRepository.findById(id).orElseThrow().isNotificationsActives()).isFalse();

        rechercheService.basculerNotifications("alice", id);
        assertThat(rechercheRepository.findById(id).orElseThrow().isNotificationsActives()).isTrue();
    }

    @Test
    void supprimerRetireLaRecherche() {
        Long id = velosALyon.getId();

        rechercheService.supprimer("alice", id);
        assertThat(rechercheRepository.existsById(id)).isFalse();
    }

    @Test
    @WithMockUser(username = "bob")   // remplace alice pour ce test seulement
    void unAutreUtilisateurEstRefuse() {
        Long id = velosALyon.getId();

        assertThatThrownBy(() -> rechercheService.basculerNotifications("bob", id))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> rechercheService.supprimer("bob", id))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(rechercheRepository.existsById(id)).isTrue();
        assertThat(rechercheRepository.findById(id).orElseThrow().isNotificationsActives()).isTrue();
    }
}
