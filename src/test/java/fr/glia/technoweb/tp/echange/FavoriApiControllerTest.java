package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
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
class FavoriApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private Annonce canape;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(alice, "Vélo enfant"));
        canape = annonceRepository.save(annonce(alice, "Canapé"));
        favoriRepository.save(new Favori(alice, velo));
    }

    @AfterEach
    void nettoyer() {
        favoriRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    @Test
    @WithMockUser("alice")
    void laListeEstServieEnHalAvecPaginationEtLiensVersLesAnnonces() throws Exception {
        mockMvc.perform(get("/favoris").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._embedded.favoris.length()").value(1))
                .andExpect(jsonPath("$._embedded.favoris[0]._links.self.href",
                        endsWith("/favoris/" + velo.getId())))
                .andExpect(jsonPath("$._embedded.favoris[0]._links.annonce.href",
                        endsWith("/annonces/" + velo.getId())))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    @WithMockUser("bob")
    void chacunNeVoitQueSesFavoris() throws Exception {
        mockMvc.perform(get("/favoris").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void laListeExigeUneConnexion() throws Exception {
        mockMvc.perform(get("/favoris").accept(MediaTypes.HAL_JSON)).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser("alice")
    void unFavoriExistantSeConsulte() throws Exception {
        mockMvc.perform(get("/favoris/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.annonce.href", endsWith("/annonces/" + velo.getId())));
    }

    @Test
    @WithMockUser("alice")
    void uneAnnonceQuiNEstPasEnFavoriDonneUne404() throws Exception {
        mockMvc.perform(get("/favoris/{id}", canape.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser("alice")
    void ajouterUnFavoriEstIdempotent() throws Exception {
        mockMvc.perform(put("/favoris/{id}", canape.getId()).with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/favoris/" + canape.getId())));
        mockMvc.perform(put("/favoris/{id}", canape.getId()).with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk());

        assertThat(favoriRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser("alice")
    void ajouterUneAnnonceInconnueDonneUne404() throws Exception {
        mockMvc.perform(put("/favoris/{id}", 999_999).with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser("alice")
    void retirerUnFavoriRenvoie204() throws Exception {
        mockMvc.perform(delete("/favoris/{id}", velo.getId()).with(csrf()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNoContent());

        assertThat(favoriRepository.count()).isZero();
    }
}
