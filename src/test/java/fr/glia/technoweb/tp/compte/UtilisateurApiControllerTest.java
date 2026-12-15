package fr.glia.technoweb.tp.compte;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UtilisateurApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @BeforeEach
    void creerUtilisateurs() {
        utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
    }

    @AfterEach
    void nettoyer() {
        utilisateurRepository.deleteAll();
    }

    @Test
    @WithMockUser("bob")
    void leProfilPublicExposeLePseudoSansDonneesPrivees() throws Exception {
        mockMvc.perform(get("/utilisateurs/alice").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/utilisateurs/alice")))
                .andExpect(content().string(not(containsString("alice@example.org"))))
                .andExpect(content().string(not(containsString("hash"))))
                .andExpect(jsonPath("$._links.favoris").doesNotExist());
    }

    @Test
    @WithMockUser("alice")
    void sonPropreProfilPropose_SesFavorisEtSesConversations() throws Exception {
        mockMvc.perform(get("/utilisateurs/alice").accept(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._links.favoris.href", endsWith("/favoris")))
                .andExpect(jsonPath("$._links.conversations.href", endsWith("/conversations")));
    }

    @Test
    @WithMockUser("bob")
    void unUtilisateurInconnuDonneUne404() throws Exception {
        mockMvc.perform(get("/utilisateurs/inconnu").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void unVisiteurAnonymeRecoitUne401() throws Exception {
        mockMvc.perform(get("/utilisateurs/alice").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isUnauthorized());
    }
}
