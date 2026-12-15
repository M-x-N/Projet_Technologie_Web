package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class FavoriControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo enfant", "Vélo en bon état", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @AfterEach
    void nettoyer() {
        favoriRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void laListeDesFavorisExigeUneConnexion() throws Exception {
        mockMvc.perform(get("/favoris").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void ajouterUnFavoriExigeUneConnexion() throws Exception {
        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertThat(favoriRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = "alice")
    void ajouterUnFavoriRevientSurLAnnonce() throws Exception {
        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()));

        assertThat(favoriRepository.existsByUtilisateurUsernameAndAnnonceId("alice", velo.getId())).isTrue();
    }

    @Test
    @WithMockUser(username = "alice")
    void retirerUnFavoriRevientSurLAnnonce() throws Exception {
        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()));

        mockMvc.perform(post("/favoris/{id}/retrait", velo.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()));

        assertThat(favoriRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = "alice")
    void sansJetonCsrfLAjoutEstInterdit() throws Exception {
        mockMvc.perform(post("/favoris/{id}", velo.getId())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void ajouterUneAnnonceInconnueRenvoie404() throws Exception {
        mockMvc.perform(post("/favoris/{id}", 9999).with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "alice")
    void laListeAfficheLesAnnoncesEnFavoriOuUnMessageSiAucune() throws Exception {
        mockMvc.perform(get("/favoris").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucun favori")));

        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()));

        mockMvc.perform(get("/favoris").accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Vélo enfant")))
                .andExpect(content().string(not(containsString("Aucun favori"))));
    }

    @Test
    @WithMockUser(username = "alice")
    void leDetailProposeAjouterPuisRetirer() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Ajouter aux favoris")))
                .andExpect(content().string(not(containsString("Retirer des favoris"))));

        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()));

        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Retirer des favoris")))
                .andExpect(content().string(not(containsString("Ajouter aux favoris"))));
    }

    @Test
    @WithMockUser(username = "alice")
    void laListeSignaleLesAnnoncesEnFavori() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(content().string(not(containsString("En favori"))));

        mockMvc.perform(post("/favoris/{id}", velo.getId()).with(csrf()));

        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("En favori")));
    }

    @Test
    void leDetailNeProposeAucunFavoriAUnVisiteurAnonyme() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("favoris"))));
    }
}
