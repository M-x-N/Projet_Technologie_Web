package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class InscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @AfterEach
    void nettoyer() {
        utilisateurRepository.deleteAll();
    }

    private ResultActions inscrire(String username, String email, String motDePasse, String confirmation)
            throws Exception {
        return mockMvc.perform(post("/inscription").with(csrf())
                .param("username", username)
                .param("email", email)
                .param("motDePasse", motDePasse)
                .param("confirmation", confirmation));
    }

    @Test
    void leFormulaireEstPublic() throws Exception {
        mockMvc.perform(get("/inscription"))
                .andExpect(status().isOk())
                .andExpect(view().name("compte/inscription"));
    }

    @Test
    void uneInscriptionValideCreeUnCompteAuMotDePasseHache() throws Exception {
        inscrire("alice", "alice@example.org", "motdepasse1", "motdepasse1")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?inscrit"));

        Utilisateur alice = utilisateurRepository.findByUsername("alice").orElseThrow();
        assertThat(alice.getEmail()).isEqualTo("alice@example.org");
        assertThat(alice.getPasswordHash()).startsWith("{bcrypt}").doesNotContain("motdepasse1");
    }

    @Test
    void lePouvoirSeConnecterApresInscription() throws Exception {
        inscrire("alice", "alice@example.org", "motdepasse1", "motdepasse1");

        mockMvc.perform(formLogin().user("alice").password("motdepasse1"))
                .andExpect(authenticated().withUsername("alice"));
    }

    @Test
    void desChampsInvalidesRaffichentLeFormulaireSansCreerDeCompte() throws Exception {
        inscrire("", "pas-un-email", "court", "court")
                .andExpect(status().isOk())
                .andExpect(view().name("compte/inscription"))
                .andExpect(model().attributeHasFieldErrors("formulaire", "username", "email", "motDePasse"));

        assertThat(utilisateurRepository.count()).isZero();
    }

    @Test
    void uneConfirmationDifferenteEstRefusee() throws Exception {
        inscrire("alice", "alice@example.org", "motdepasse1", "autrechose1")
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("formulaire", "confirmation"));

        assertThat(utilisateurRepository.count()).isZero();
    }

    @Test
    void unEmailDejaUtiliseEstRefuse() throws Exception {
        inscrire("alice", "alice@example.org", "motdepasse1", "motdepasse1");

        inscrire("autre", "alice@example.org", "motdepasse1", "motdepasse1")
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("formulaire", "email"));

        assertThat(utilisateurRepository.count()).isEqualTo(1);
    }

    @Test
    void unPseudoDejaUtiliseEstRefuse() throws Exception {
        inscrire("alice", "alice@example.org", "motdepasse1", "motdepasse1");

        inscrire("alice", "autre@example.org", "motdepasse1", "motdepasse1")
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("formulaire", "username"));

        assertThat(utilisateurRepository.count()).isEqualTo(1);
    }

    @Test
    void sansJetonCsrfLInscriptionEstInterdite() throws Exception {
        mockMvc.perform(post("/inscription")
                .param("username", "alice").param("email", "alice@example.org")
                .param("motDePasse", "motdepasse1").param("confirmation", "motdepasse1"))
                .andExpect(status().isForbidden());
    }
}
