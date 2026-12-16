package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.With;

@SpringBootTest
@AutoConfigureMockMvc
class ModificationAnnonceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private AnnonceService annonceService;

    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo rouge", "Vélo en bon état", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Auvergne-Rhône-Alpes", "France"),
                Set.of("vélo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // envoie le formulaire de modification de l'annonce avec le titre donné
    private MockHttpServletRequestBuilder modification(String titre) {
        return post("/annonces/{id}", velo.getId()).with(csrf()).accept(MediaType.TEXT_HTML)
                .param("titre", titre)
                .param("description", "Vélo en bon état")
                .param("etat", "BON_ETAT")
                .param("ville", "Lyon")
                .param("region", "Auvergne-Rhône-Alpes")
                .param("pays", "France")
                .param("modesRemise", "MAIN_PROPRE")
                .param("motsCles", "vélo");
    }

    private String titreEnBase() {
        return annonceService.trouver(velo.getId()).getTitre();
    }

    @Test
    @WithMockUser(username = "alice")
    void afficherSonAnnonce() throws Exception {
        mockMvc.perform(get("/annonces/{id}/edition", velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/formulaire"))
                .andExpect(content().string(containsString("value=\"Lyon\"")));    }

    @Test
    @WithMockUser(username = "bob")
    void bobNePeutPasOuvrirLeFormulaire() throws Exception {
        mockMvc.perform(get("/annonces/{id}/edition", velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void modificationEffectuee() throws Exception {
        mockMvc.perform(modification("Vélo bleu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()))
                .andExpect(flash().attribute("message", "Votre annonce a été modifiée."));
        assertThat(titreEnBase()).isEqualTo("Vélo bleu");
    }

    @Test
    @WithMockUser(username = "bob")
    void bobNePeutPasModifierLAnnonceDAlice() throws Exception {
        mockMvc.perform(modification("Vélo volé"))
                .andExpect(status().isForbidden());
        assertThat(titreEnBase()).isEqualTo("Vélo rouge");
    }

    @Test
    @WithMockUser(username = "alice")
    void modificationAvecTitreVide() throws Exception {
        mockMvc.perform(modification(""))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/formulaire"))
                .andExpect(content().string(containsString("Le titre est obligatoire")));
        assertThat(titreEnBase()).isEqualTo("Vélo rouge");
    }
}

