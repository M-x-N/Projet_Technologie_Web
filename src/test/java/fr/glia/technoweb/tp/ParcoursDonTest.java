package fr.glia.technoweb.tp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import fr.glia.technoweb.tp.echange.ConversationRepository;
import fr.glia.technoweb.tp.echange.FavoriRepository;
import fr.glia.technoweb.tp.echange.LotRepository;

// parcours complet, sans simuler l'authentification : inscription, connexion par formulaire, puis tout l'échange
@SpringBootTest
@AutoConfigureMockMvc
class ParcoursDonTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @AfterEach
    void nettoyer() {
        conversationRepository.deleteAll();
        lotRepository.deleteAll();
        favoriRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private Cookie inscrireEtConnecter(String pseudo) throws Exception {
        mockMvc.perform(post("/inscription").with(csrf())
                        .param("username", pseudo).param("email", pseudo + "@example.org")
                        .param("motDePasse", "motdepasse").param("confirmation", "motdepasse"))
                .andExpect(status().is3xxRedirection());
        // les sessions sont en base (Spring Session JDBC) : on rejoue le cookie SESSION
        Cookie session = mockMvc.perform(post("/login").with(csrf())
                        .param("username", pseudo).param("password", "motdepasse"))
                .andExpect(redirectedUrl("/"))
                .andReturn().getResponse().getCookie("SESSION");
        assertThat(session).isNotNull();
        return session;
    }

    private static Long identifiantFinal(String urlRedirection) {
        return Long.valueOf(urlRedirection.substring(urlRedirection.lastIndexOf('/') + 1));
    }

    @Test
    void unDonVaDeLaPublicationALaConclusion() throws Exception {
        Cookie alice = inscrireEtConnecter("alice");
        Cookie bob = inscrireEtConnecter("bob");

        // alice publie une annonce
        String urlAnnonce = mockMvc.perform(post("/annonces").cookie(alice).with(csrf())
                        .param("titre", "Vélo enfant").param("description", "Un vélo en bon état")
                        .param("etat", "BON_ETAT").param("ville", "Clermont-Ferrand")
                        .param("region", "Auvergne-Rhône-Alpes").param("pays", "France")
                        .param("modesRemise", "MAIN_PROPRE").param("motsCles", "velo, enfant"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        Long annonceId = identifiantFinal(urlAnnonce);

        // bob la met en favori et la retrouve dans sa liste
        mockMvc.perform(post("/favoris/{id}", annonceId).cookie(bob).with(csrf()))
                .andExpect(status().is3xxRedirection());
        String pageFavoris = mockMvc.perform(get("/favoris").cookie(bob).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(pageFavoris).contains("Vélo enfant");

        // alice regroupe son annonce dans un lot
        String urlLot = mockMvc.perform(post("/lots").cookie(alice).with(csrf())
                        .param("titre", "Affaires d'enfant").param("description", "Pour un enfant")
                        .param("annonceIds", annonceId.toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        Long lotId = identifiantFinal(urlLot);

        // bob contacte alice au sujet du lot
        String urlConversation = mockMvc.perform(post("/conversations/lots/{id}", lotId).cookie(bob).with(csrf())
                        .param("contenu", "Le lot est-il toujours libre ?"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        Long conversationId = identifiantFinal(urlConversation);

        // alice lit le message, répond, puis marque le don comme conclu
        mockMvc.perform(get("/conversations/{id}", conversationId).cookie(alice).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Le lot est-il toujours libre ?")));
        mockMvc.perform(post("/conversations/{id}/messages", conversationId).cookie(alice).with(csrf())
                        .param("contenu", "Oui, venez samedi"))
                .andExpect(status().is3xxRedirection());

        // bob ne peut pas décider à la place d'alice
        mockMvc.perform(post("/conversations/{id}/statut", conversationId).cookie(bob).with(csrf())
                        .param("statut", "DONNEE"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/conversations/{id}/statut", conversationId).cookie(alice).with(csrf())
                        .param("statut", "DONNEE"))
                .andExpect(status().is3xxRedirection());

        // le statut se propage à l'annonce, au lot et à la conversation, côté HAL comme en base
        Annonce annonce = annonceRepository.findById(annonceId).orElseThrow();
        assertThat(annonce.getStatut()).isEqualTo(StatutAnnonce.DONNEE);
        mockMvc.perform(get("/lots/{id}", lotId).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DONNEE"));
        mockMvc.perform(get("/conversations/{id}", conversationId).cookie(bob).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutDon").value("DONNEE"))
                .andExpect(jsonPath("$.messages.length()").value(2));
    }
}
