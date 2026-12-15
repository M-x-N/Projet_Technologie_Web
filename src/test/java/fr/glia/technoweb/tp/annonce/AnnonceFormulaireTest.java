package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AnnonceFormulaireTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @BeforeEach
    void creerAlice() {
        utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // envoi du formulaire tel qu'un navigateur le ferait (champs + jeton CSRF)
    private static MockHttpServletRequestBuilder envoi(String titre) {
        return post("/annonces").with(csrf()).accept(MediaType.TEXT_HTML)
                .param("titre", titre)
                .param("description", "Vélo rouge, freins révisés.")
                .param("etat", "BON_ETAT")
                .param("ville", "Lyon")
                .param("region", "Auvergne-Rhône-Alpes")
                .param("pays", "France")
                .param("modesRemise", "MAIN_PROPRE", "ENVOI")
                .param("motsCles", "Vélo, enfant");
    }

    @Test
    void unVisiteurAnonymeEstRenvoyeVersLaConnexion() throws Exception {
        mockMvc.perform(get("/annonces/nouvelle").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser("alice")
    void leFormulaireEstAfficheUneFoisConnecte() throws Exception {
        mockMvc.perform(get("/annonces/nouvelle").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/formulaire"))
                .andExpect(content().string(containsString("Publier une annonce")));
    }

    @Test
    @WithMockUser("alice")
    void uneAnnonceValideEstPublieeEtAfficheeAvecUnMessage() throws Exception {
        mockMvc.perform(envoi("Vélo enfant"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/annonces/*"))
                .andExpect(flash().attribute("message", "Votre annonce a été publiée."));

        assertThat(annonceRepository.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser("alice")
    void unTitreManquantReafficheLeFormulaireSansRienCreer() throws Exception {
        mockMvc.perform(envoi(""))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/formulaire"))
                .andExpect(content().string(containsString("Le titre est obligatoire")))
                // la saisie est conservée
                .andExpect(content().string(containsString("value=\"Lyon\"")));

        assertThat(annonceRepository.count()).isZero();
    }
}
