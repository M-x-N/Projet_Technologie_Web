package fr.glia.technoweb.tp.compte;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecuriteMinimaleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void creerUtilisateur() {
        utilisateurRepository.save(new Utilisateur("alice", "alice@example.org",
                passwordEncoder.encode("motdepasse")));
    }

    @AfterEach
    void nettoyer() {
        utilisateurRepository.deleteAll();
    }

    @Test
    void laListeDesAnnoncesEstPubliqueEnLecture() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk());
    }

    @Test
    void laPageDeConnexionEstPublique() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void uneEcritureAnonymeRedirigeVersLaConnexion() throws Exception {
        mockMvc.perform(post("/annonces").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void laConnexionParFormulaireAuthentifieUnUtilisateurExistant() throws Exception {
        mockMvc.perform(formLogin().user("alice").password("motdepasse"))
                .andExpect(authenticated().withUsername("alice"));
    }

    @Test
    void unMauvaisMotDePasseNAuthentifiePas() throws Exception {
        mockMvc.perform(formLogin().user("alice").password("incorrect"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}
