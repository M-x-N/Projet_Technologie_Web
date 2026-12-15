package fr.glia.technoweb.tp.echange;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

// liens favori / contacter / ajouter à un lot ajoutés aux annonces de Kilian
@SpringBootTest
@AutoConfigureMockMvc
class LiensAnnonceProcessorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("claire", "claire@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo enfant", "Description", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    @WithMockUser("claire")
    void unAutreUtilisateurPeutMettreEnFavoriEtContacter() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.favori.href", endsWith("/favoris/" + velo.getId())))
                .andExpect(jsonPath("$._links.contacter.href",
                        endsWith("/conversations/annonces/" + velo.getId())))
                .andExpect(jsonPath("$._links.ajouter-a-un-lot").doesNotExist());
    }

    @Test
    @WithMockUser("alice")
    void lAuteurPeutRegrouperSonAnnonceDansUnLotMaisPasSeContacter() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._links.ajouter-a-un-lot.href", endsWith("/lots")))
                .andExpect(jsonPath("$._links.contacter").doesNotExist());
    }

    @Test
    void unVisiteurNeRecoitAucunLienDAction() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.favori").doesNotExist())
                .andExpect(jsonPath("$._links.contacter").doesNotExist())
                .andExpect(jsonPath("$._links.ajouter-a-un-lot").doesNotExist());
    }

    @Test
    @WithMockUser("claire")
    void lesListesPortentLeLienFavori() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._embedded.annonces[0]._links.favori.href",
                        endsWith("/favoris/" + velo.getId())));
    }
}
