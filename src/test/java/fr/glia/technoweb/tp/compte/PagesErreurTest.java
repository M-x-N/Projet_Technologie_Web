package fr.glia.technoweb.tp.compte;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PagesErreurTest {

    private static final String CODE_ERREUR = "jakarta.servlet.error.status_code";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void uneRequeteSansJetonCsrfEstRefuseeEn403() throws Exception {
        mockMvc.perform(post("/annonces")).andExpect(status().isForbidden());
    }

    @Test
    void unClientDeLApiNonConnecteRecoitUne401AuLieuDUneRedirection() throws Exception {
        mockMvc.perform(post("/annonces").with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lePageDErreur403EstRendueEnHtml() throws Exception {
        mockMvc.perform(get("/error").requestAttr(CODE_ERREUR, 403).accept(MediaType.TEXT_HTML))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"))
                .andExpect(content().string(containsString("Accès refusé")));
    }

    @Test
    void lePageDErreur401EstRendueEnHtml() throws Exception {
        mockMvc.perform(get("/error").requestAttr(CODE_ERREUR, 401).accept(MediaType.TEXT_HTML))
                .andExpect(status().isUnauthorized())
                .andExpect(view().name("error/401"))
                .andExpect(content().string(containsString("Authentification requise")));
    }

    @Test
    void lePageDErreurRestAccessibleApresUneRequeteEnEcriture() throws Exception {
        // la redirection interne vers /error garde la méthode d'origine (POST)
        mockMvc.perform(post("/error").with(csrf()).requestAttr(CODE_ERREUR, 403))
                .andExpect(status().isForbidden());
    }
}
