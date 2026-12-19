package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private RechercheSauvegardee rechercheDAlice;
    private Notification notificationDAlice;
    private Notification notificationDeBob;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(bob, "Velo rouge"));
        Annonce table = annonceRepository.save(annonce(alice, "Table basse"));
        rechercheDAlice = rechercheRepository.save(new RechercheSauvegardee(alice,
                "Velos a Lyon", CriteresRecherche.aucun()));
        RechercheSauvegardee rechercheDeBob = rechercheRepository.save(new RechercheSauvegardee(bob,
                "Tables a Lyon", CriteresRecherche.aucun()));
        notificationDAlice = notificationRepository.save(new Notification(rechercheDAlice, velo));
        notificationDeBob = notificationRepository.save(new Notification(rechercheDeBob, table));
    }

    @AfterEach
    void nettoyer() {
        notificationRepository.deleteAll();
        rechercheRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Une region", "France"), Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    @Test
    void unAnonymeRecoitUne401() throws Exception {
        mockMvc.perform(get("/notifications").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "alice")
    void laListeNeContientQueMesNotifications() throws Exception {
        mockMvc.perform(get("/notifications").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.notifications.length()").value(1))
                .andExpect(jsonPath("$._embedded.notifications[0].titreAnnonce").value("Velo rouge"))
                .andExpect(jsonPath("$._embedded.notifications[0].lue").value(false));
    }

    @Test
    @WithMockUser(username = "alice")
    void leDetailExposeLesLiensVersLAnnonceEtLaRecherche() throws Exception {
        Long id = notificationDAlice.getId();

        mockMvc.perform(get("/notifications/{id}", id).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomRecherche").value("Velos a Lyon"))
                .andExpect(jsonPath("_links.self.href", endsWith("/notifications/" + id)))
                .andExpect(jsonPath("_links.annonce.href", endsWith("/annonces/" + velo.getId())))
                .andExpect(jsonPath("_links.recherche.href", endsWith("/recherches/" + rechercheDAlice.getId())));
    }

    @Test
    @WithMockUser(username = "alice")
    void laNotificationDUnAutreDonneUne403() throws Exception {
        mockMvc.perform(get("/notifications/{id}", notificationDeBob.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void marquerCommeLueParPatch() throws Exception {
        mockMvc.perform(patch("/notifications/{id}", notificationDAlice.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lue\": true}")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lue").value(true));

        assertThat(notificationRepository.findById(notificationDAlice.getId()).orElseThrow().isLue()).isTrue();
    }

    @Test
    @WithMockUser(username = "alice")
    void uneNotificationNeRedevientPasNonLue() throws Exception {
        mockMvc.perform(patch("/notifications/{id}", notificationDAlice.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lue\": false}")
                .with(csrf()))
                .andExpect(status().isBadRequest());

        assertThat(notificationRepository.findById(notificationDAlice.getId()).orElseThrow().isLue()).isFalse();
    }
}
