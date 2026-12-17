package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class RechercheApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private RechercheSauvegardee velosALyon;
    private RechercheSauvegardee tablesAParis;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velosALyon = rechercheRepository.save(new RechercheSauvegardee(alice, "Velos a Lyon",
                new CriteresRecherche(null, "velo", "Lyon", null, null, null)));
        tablesAParis = rechercheRepository.save(new RechercheSauvegardee(bob, "Tables a Paris",
                new CriteresRecherche(null, "table", "Paris", null, null, null)));
    }

    @AfterEach
    void nettoyer() {
        rechercheRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // corps JSON d'une nouvelle recherche, avec un seul critère (le mot-clé)
    private static String json(String nom, String motCle) {
        return """
                {"nom": "%s", "criteres": {"motCle": "%s"}}
                """.formatted(nom, motCle);
    }

    @Test
    void unAnonymeRecoitUne401() throws Exception {
        mockMvc.perform(get("/recherches").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "alice")
    void laListeNeContientQueMesRecherches() throws Exception {
        mockMvc.perform(get("/recherches").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.recherches.length()").value(1))
                .andExpect(jsonPath("$._embedded.recherches[0].nom").value("Velos a Lyon"));
    }

    @Test
    @WithMockUser(username = "alice")
    void leDetailExposeLesCriteresEtLesLiens() throws Exception {
        Long id = velosALyon.getId();

        mockMvc.perform(get("/recherches/{id}", velosALyon.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.criteres.motCle").value("velo"))
                .andExpect(jsonPath("$.notificationsActives").value(true))
                .andExpect(jsonPath("$._links.self.href", endsWith("/recherches/" + id)))
                .andExpect(jsonPath("$._links.annonces.href", endsWith("/annonces?motCle=velo&ville=Lyon")));

    }

    @Test
    @WithMockUser(username = "alice")
    void laRechercheDUnAutreDonneUne403() throws Exception {
        mockMvc.perform(get("/recherches/{id}", tablesAParis.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void sauvegarderRenvoie201AvecSonUrl() throws Exception {
        mockMvc.perform(post("/recherches").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("Tables", "table"))
                .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/recherches/")))
                .andExpect(jsonPath("$.nom").value("Tables"));

        assertThat(rechercheRepository.count()).isEqualTo(3);
    }

    @Test
    @WithMockUser(username = "alice")
    void unNomVideDonneUne400() throws Exception {
        mockMvc.perform(post("/recherches").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("", "table"))
                .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isBadRequest());

        assertThat(rechercheRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser(username = "alice")
    void desactiverLesNotificationsParPatch() throws Exception {
        Long id = velosALyon.getId();

        mockMvc.perform(patch("/recherches/{id}", id).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"notificationsActives\": false}")
                .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationsActives").value(false));

        assertThat(rechercheRepository.findById(id).orElseThrow().isNotificationsActives()).isFalse();
    }

    @Test
    @WithMockUser(username = "alice")
    void supprimerRenvoie204() throws Exception {
        Long id = velosALyon.getId();

        mockMvc.perform(delete("/recherches/{id}", velosALyon.getId()).with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNoContent());

        assertThat(rechercheRepository.existsById(id)).isFalse();
    }
}
