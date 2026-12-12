package fr.glia.technoweb.tp.annonce;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests fonctionnels de la représentation HAL : mêmes URL que les pages HTML,
 * autre en-tête Accept.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class AnnonceApiControllerTest {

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
    void leDetailEstServiEnHalAvecSesLiens() throws Exception {
        Annonce annonce = enregistrer("Vélo enfant");

        mockMvc.perform(get("/annonces/{id}", annonce.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.titre").value("Vélo enfant"))
                .andExpect(jsonPath("$.etat").value("BON_ETAT"))
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"))
                .andExpect(jsonPath("$.zone.ville").value("Clermont-Ferrand"))
                .andExpect(jsonPath("$.motsCles", containsInAnyOrder("velo", "enfant")))
                .andExpect(jsonPath("$.modesRemise", containsInAnyOrder("MAIN_PROPRE")))
                .andExpect(jsonPath("$._links.self.href", endsWith("/annonces/" + annonce.getId())))
                .andExpect(jsonPath("$._links.annonces.href", endsWith("/annonces")));
    }

    @Test
    void laListeEstServieEnHalAvecPagination() throws Exception {
        enregistrer("Vélo enfant");
        enregistrer("Canapé");

        mockMvc.perform(get("/annonces").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.annonces.length()").value(2))
                .andExpect(jsonPath("$._embedded.annonces[0]._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.annonces[0].motsCles").doesNotExist())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void leJsonSimpleEstAussiAccepte() throws Exception {
        Annonce annonce = enregistrer("Vélo enfant");

        mockMvc.perform(get("/annonces/{id}", annonce.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Vélo enfant"));
    }

    @Test
    void uneAnnonceInexistanteRenvoie404EnHal() throws Exception {
        mockMvc.perform(get("/annonces/{id}", 999_999).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound());
    }
}
