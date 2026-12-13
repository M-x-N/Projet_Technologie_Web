package fr.glia.technoweb.tp.annonce;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class AnnonceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur utilisateur;

    @BeforeEach
    void creerUtilisateur() {
        utilisateur = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private Annonce enregistrer(Utilisateur utilisateur, String titre) {
        ZoneGeo zone = new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France");
        return annonceRepository.save(new Annonce(utilisateur, titre, "Vélo pour enfant en bon état", Etat.BON_ETAT,
                zone, Set.of("velo", "enfant"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @Test
    void laListeAfficheLesAnnonces() throws Exception {
        enregistrer(utilisateur, "Vélo enfant");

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
        Annonce annonce = enregistrer(utilisateur, "Vélo enfant");

        mockMvc.perform(get("/annonces/{id}", annonce.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("annonce/detail"))
                .andExpect(content().string(containsString("Vélo pour enfant en bon état")))
                .andExpect(content().string(containsString("Clermont-Ferrand")))
                .andExpect(content().string(containsString("Main propre")))
                .andExpect(content().string(containsString("velo")))
                .andExpect(content().string(containsString("Disponible")))
                .andExpect(content().string(containsString("alice")));
    }

    @Test
    void uneAnnonceInexistanteRenvoie404() throws Exception {
        mockMvc.perform(get("/annonces/{id}", 999_999).accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotFound());
    }

    @Test
    void laRechercheFiltreEnHtml() throws Exception {
        enregistrer(utilisateur, "Vélo enfant");
        enregistrer(utilisateur, "Canapé");

        mockMvc.perform(get("/annonces").param("texte", "canapé").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Canapé")))
                .andExpect(content().string(not(containsString("Vélo enfant"))));
    }

    @Test
    void leFormulaireEstPrerempli() throws Exception {
        mockMvc.perform(get("/annonces").param("texte", "lyon").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"lyon\"")));
    }

    @Test
    void aucunResultatAfficheUnMessage() throws Exception {
        mockMvc.perform(get("/annonces").param("texte", "introuvable").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune annonce ne correspond à votre recherche")));
    }

    @Test
    void laPageSuivanteConserveLesCriteres() throws Exception {
        for (int i = 0; i < 21; i++) enregistrer(utilisateur, "Canapé " + i);

        mockMvc.perform(get("/annonces").param("texte", "canap").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("texte=canap")))
                .andExpect(content().string(containsString("page=1")));
    }

    @Test
    void unEtatInconnuRenvoie400EnHtml() throws Exception {
        mockMvc.perform(get("/annonces").param("etat", "inconnu").accept(MediaType.TEXT_HTML))
                .andExpect(status().isBadRequest());
    }
}
