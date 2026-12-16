package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class RechercheControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private RechercheSauvegardee velosALyon;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velosALyon = rechercheRepository.save(new RechercheSauvegardee(alice, "Velos a Lyon",
                new CriteresRecherche(null, "velo", "Lyon", null, null, null)));
        rechercheRepository.save(new RechercheSauvegardee(bob, "Tables a Paris",
                new CriteresRecherche(null, "table", "Paris", null, null, null)));
    }

    @AfterEach
    void nettoyer() {
        rechercheRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void unAnonymeEstRedirigeVersLaConnexion() throws Exception {
        mockMvc.perform(get("/recherches").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "alice")
    void laPageNAfficheQueSesRecherches() throws Exception {
        mockMvc.perform(get("/recherches").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Tables a Paris"))))
                .andExpect(content().string(containsString("Velos a Lyon")));
    }

    @Test
    @WithMockUser(username = "alice")
    void laPageProposeDeRelancerLaRecherche() throws Exception {
        mockMvc.perform(get("/recherches").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/annonces?motCle=velo&amp;ville=Lyon\"")));
    }

    @Test
    @WithMockUser(username = "alice")
    void basculerDesactiveLesNotifications() throws Exception {
        Long id = velosALyon.getId();
        mockMvc.perform(post("/recherches/" + id + "/notifications").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recherches"))
                .andExpect(flash().attribute("message", "Notifications désactivées."));
        assertThat(rechercheRepository.findById(id).orElseThrow().isNotificationsActives()).isFalse();
    }

    @Test
    @WithMockUser(username = "alice")
    void supprimerRetireLaRecherche() throws Exception {
        Long id = velosALyon.getId();
        mockMvc.perform(post("/recherches/" + id + "/suppression").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recherches"))
                .andExpect(flash().attribute("message", "Votre recherche a été supprimée."));
        assertThat(rechercheRepository.existsById(id)).isFalse();
    }

    @Test
    @WithMockUser(username = "bob")
    void unAutreUtilisateurEstRefuse() throws Exception {
        Long id = velosALyon.getId();

        mockMvc.perform(post("/recherches/" + id + "/suppression").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(rechercheRepository.existsById(id)).isTrue();
    }

    @Test
    @WithMockUser(username = "alice")
    void sauvegarderEnregistreLaRecherche() throws Exception {
        mockMvc.perform(post("/recherches").with(csrf()).param("nom", "Tables a Lyon").param("motCle", "table").param("ville", "Lyon"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recherches"))
                .andExpect(flash().attribute("message", "Votre recherche a été sauvegardée."));
        assertThat(rechercheRepository.findByProprietaireUsernameOrderByDateCreationDescIdDesc("alice"))
                .extracting(RechercheSauvegardee::getNom)
                .contains("Tables a Lyon");
    }

    @Test
    @WithMockUser(username = "alice")
    void sauvegardeSansNomEstRefuse() throws Exception {
        mockMvc.perform(post("/recherches").with(csrf()).param("nom", "").param("ville", "Lyon"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces?ville=Lyon"))
                .andExpect(flash().attribute("erreur", "Le nom de la recherche est obligatoire."));
        assertThat(rechercheRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser(username = "alice")
    void leFormulaireDeSauvegardeEstProposeAuxConnectes() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/recherches\"")));
    }

    @Test
    void leFormulaireDeSauvegardeNEstPasProposeAuxAnonymes() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("action=\"/recherches\""))));
    }
}
