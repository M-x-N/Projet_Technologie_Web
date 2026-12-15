package fr.glia.technoweb.tp.annonce;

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

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class MesAnnoncesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private AnnonceService annonceService;

    private Annonce veloRouge;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        veloRouge = annonceRepository.save(annonce(alice, "Vélo rouge"));
        annonceRepository.save(annonce(bob, "Table de Bob"));
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Auvergne-Rhône-Alpes", "France"),
                Set.of("divers"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void lUtilisateurDeconnecteEstRenvoyeVersLeLogin() throws Exception {
        mockMvc.perform(get("/annonces/miennes").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser("alice")
    void aliceNeVoitQueSesAnnonces() throws Exception {
        mockMvc.perform(get("/annonces/miennes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Table de Bob"))))
                .andExpect(content().string(containsString("Vélo rouge")));
    }

    @Test
    @WithMockUser("alice")
    void leStatutDeLAnnonceEstBienAffiche() throws Exception {
        annonceService.changerStatut("alice", veloRouge.getId(), StatutAnnonce.DONNEE);
        mockMvc.perform(get("/annonces/miennes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vélo rouge")))
                .andExpect(content().string(containsString("Donnée")));
    }
}
