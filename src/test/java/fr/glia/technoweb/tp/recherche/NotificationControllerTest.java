package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
class NotificationControllerTest {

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

    private Notification notificationDAlice;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        Annonce velo = annonceRepository.save(annonce(bob, "Velo rouge"));
        Annonce table = annonceRepository.save(annonce(alice, "Table basse"));
        RechercheSauvegardee rechercheDAlice = rechercheRepository.save(new RechercheSauvegardee(alice,
                "Velos a Lyon", CriteresRecherche.aucun()));
        RechercheSauvegardee rechercheDeBob = rechercheRepository.save(new RechercheSauvegardee(bob,
                "Tables a Lyon", CriteresRecherche.aucun()));
        notificationDAlice = notificationRepository.save(new Notification(rechercheDAlice, velo));
        notificationRepository.save(new Notification(rechercheDeBob, table));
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
    void unAnonymeEstRedirigeVersLaConnexion() throws Exception {
        mockMvc.perform(get("/notifications").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "alice")
    void laPageNAfficheQueSesNotifications() throws Exception {
        mockMvc.perform(get("/notifications").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Table basse"))))
                .andExpect(content().string(containsString("Velos a Lyon")))
                .andExpect(content().string(containsString("Velo rouge")));
    }

    @Test
    @WithMockUser(username = "alice")
    void marquerCommeLue() throws Exception {
        Long id = notificationDAlice.getId();
        mockMvc.perform(post("/notifications/" + id + "/lue").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notifications"));

        assertThat(notificationRepository.findById(id).orElseThrow().isLue()).isTrue();
    }

    @Test
    @WithMockUser(username = "bob")
    void unAutreUtilisateurNePeutPasMarquer() throws Exception {
        Long id = notificationDAlice.getId();
        mockMvc.perform(post("/notifications/" + id + "/lue").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(notificationRepository.findById(id).orElseThrow().isLue()).isFalse();
    }

    @Test
    @WithMockUser(username = "alice")
    void laBarreAfficheLeNombreDeNonLues() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Notifications (1)")));
    }
}
