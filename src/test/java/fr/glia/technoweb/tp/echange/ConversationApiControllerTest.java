package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ConversationApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private Lot lot;
    private Long conversationId;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("claire", "claire@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo enfant", "Description", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
        lot = lotRepository.save(new Lot("Affaires d'enfant", "Un lot", alice, Set.of(velo)));
        Conversation conversation = Conversation.surAnnonce(bob, velo);
        conversation.ajouterMessage(bob, "Bonjour, le vélo est-il libre ?");
        conversationId = conversationRepository.save(conversation).getId();
    }

    @AfterEach
    void nettoyer() {
        conversationRepository.deleteAll();
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static MockHttpServletRequestBuilder ecriture(MockHttpServletRequestBuilder requete, String contenu) {
        return requete.with(csrf()).contentType(MediaType.APPLICATION_JSON).accept(MediaTypes.HAL_JSON)
                .content("{\"contenu\": \"" + contenu + "\"}");
    }

    @Test
    @WithMockUser("alice")
    void laListeEstServieEnHalAvecPaginationEtLiens() throws Exception {
        mockMvc.perform(get("/conversations").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._embedded.conversations.length()").value(1))
                .andExpect(jsonPath("$._embedded.conversations[0]._links.self.href",
                        endsWith("/conversations/" + conversationId)))
                .andExpect(jsonPath("$._embedded.conversations[0]._links.annonce.href",
                        endsWith("/annonces/" + velo.getId())))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    @WithMockUser("claire")
    void laListeNeContientQueLesConversationsDuParticipant() throws Exception {
        mockMvc.perform(get("/conversations").accept(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void laListeExigeUneConnexion() throws Exception {
        mockMvc.perform(get("/conversations").accept(MediaTypes.HAL_JSON)).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser("alice")
    void leDetailExposeLesMessagesEtLesParticipants() throws Exception {
        mockMvc.perform(get("/conversations/{id}", conversationId).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interesse").value("bob"))
                .andExpect(jsonPath("$.donneur").value("alice"))
                .andExpect(jsonPath("$.messages.length()").value(1))
                .andExpect(jsonPath("$.messages[0].contenu").value("Bonjour, le vélo est-il libre ?"))
                .andExpect(jsonPath("$.messages[0].expediteur").value("bob"))
                .andExpect(jsonPath("$._links.annonce.href", endsWith("/annonces/" + velo.getId())))
                .andExpect(jsonPath("$._links.interesse.href", endsWith("/utilisateurs/bob")))
                .andExpect(jsonPath("$._links.donneur.href", endsWith("/utilisateurs/alice")));
    }

    @Test
    @WithMockUser("alice")
    void consulterLeDetailMarqueLesMessagesLus() throws Exception {
        mockMvc.perform(get("/conversations/{id}", conversationId).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk());

        assertThat(conversationRepository.compterNonLus("alice")).isZero();
    }

    @Test
    @WithMockUser("claire")
    void unTiersNePeutPasConsulterLaConversation() throws Exception {
        mockMvc.perform(get("/conversations/{id}", conversationId).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void uneConversationInconnueDonneUne404() throws Exception {
        mockMvc.perform(get("/conversations/{id}", 999_999).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser("alice")
    void repondreAjouteUnMessage() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/{id}/messages", conversationId), "Oui, venez samedi"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/conversations/" + conversationId)))
                .andExpect(jsonPath("$.messages.length()").value(2));
    }

    @Test
    @WithMockUser("alice")
    void repondreParUnMessageVideRenvoie400() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/{id}/messages", conversationId), " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser("claire")
    void unTiersNePeutPasRepondre() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/{id}/messages", conversationId), "Intrus"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("claire")
    void contacterLeDonneurDUneAnnonceOuvreUneConversation() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/annonces/{id}", velo.getId()), "Je suis intéressée"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.interesse").value("claire"));

        assertThat(conversationRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser("claire")
    void contacterLeDonneurDUnLotOuvreUneConversation() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/lots/{id}", lot.getId()), "Le lot est-il libre ?"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.lot.href", endsWith("/lots/" + lot.getId())));
    }

    @Test
    @WithMockUser("alice")
    void contacterSonPropreDonRenvoie422() throws Exception {
        mockMvc.perform(ecriture(post("/conversations/annonces/{id}", velo.getId()), "Moi"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser("alice")
    void leDonneurChangeLeStatutDuDonEnHal() throws Exception {
        mockMvc.perform(put("/conversations/{id}/statut", conversationId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaTypes.HAL_JSON)
                        .content("{\"statut\":\"RESERVEE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutDon").value("RESERVEE"));
    }

    @Test
    @WithMockUser("bob")
    void linteresseNePeutPasChangerLeStatutEnHal() throws Exception {
        mockMvc.perform(put("/conversations/{id}/statut", conversationId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaTypes.HAL_JSON)
                        .content("{\"statut\":\"DONNEE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void leDetailExposeLeStatutDuDon() throws Exception {
        mockMvc.perform(get("/conversations/{id}", conversationId).accept(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.statutDon").value("DISPONIBLE"));
    }
}
