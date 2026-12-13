package fr.glia.technoweb.tp.compte;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ConnexionTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void laPageDeConnexionEstRenduePuisLeFormulaireContientLeJetonCsrf() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("compte/connexion"))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")));
    }

    @Test
    void apresInscriptionUnMessageConfirmeLaCreationDuCompte() throws Exception {
        mockMvc.perform(get("/login").param("inscrit", ""))
                .andExpect(content().string(containsString("Votre compte a été créé")));
    }

    @Test
    void desIdentifiantsInvalidesAfficheUneErreur() throws Exception {
        mockMvc.perform(get("/login").param("error", ""))
                .andExpect(content().string(containsString("Identifiants incorrects")));
    }

    @Test
    void apresDeconnexionUnMessageEstAffiche() throws Exception {
        mockMvc.perform(get("/login").param("logout", ""))
                .andExpect(content().string(containsString("Vous êtes déconnecté")));
    }

    @Test
    @WithMockUser
    void laDeconnexionRedirigeVersLaPageDeConnexion() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    @WithMockUser
    void laDeconnexionSansJetonCsrfEstInterdite() throws Exception {
        mockMvc.perform(post("/logout")).andExpect(status().isForbidden());
    }
}
