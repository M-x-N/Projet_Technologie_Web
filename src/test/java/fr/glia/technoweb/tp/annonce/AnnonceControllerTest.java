package fr.glia.technoweb.tp.annonce;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests fonctionnels : requête HTTP jusqu'à la page rendue, avec la vraie base H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class AnnonceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
    }

    private Annonce enregistrer(String titre) {
        ZoneGeo zone = new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France");
        return annonceRepository.save(new Annonce(titre, "Vélo pour enfant en bon état", Etat.BON_ETAT,
                zone, Set.of("velo", "enfant"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @Test
    void laListeAfficheLesAnnonces() throws Exception {
        enregistrer("Vélo enfant");

        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/liste"))
                .andExpect(content().string(containsString("Vélo enfant")))
                .andExpect(content().string(containsString("Bon état")));
    }

    @Test
    void laListeVideAfficheUnMessage() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune annonce")));
    }

    @Test
    void leDetailAfficheTousLesChamps() throws Exception {
        Annonce annonce = enregistrer("Vélo enfant");

        mockMvc.perform(get("/annonces/{id}", annonce.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/detail"))
                .andExpect(content().string(containsString("Vélo pour enfant en bon état")))
                .andExpect(content().string(containsString("Clermont-Ferrand")))
                .andExpect(content().string(containsString("Main propre")))
                .andExpect(content().string(containsString("velo")))
                .andExpect(content().string(containsString("Disponible")));
    }

    @Test
    void uneAnnonceInexistanteRenvoie404() throws Exception {
        mockMvc.perform(get("/annonces/{id}", 999_999).accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotFound());
    }
}
