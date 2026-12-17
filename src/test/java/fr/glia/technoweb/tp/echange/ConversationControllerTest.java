package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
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
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ConversationControllerTest {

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

    @Test
    void laListeDesConversationsExigeUneConnexion() throws Exception {
        mockMvc.perform(get("/conversations")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser("alice")
    void laListeAfficheLesConversationsEtLesMessagesNonLus() throws Exception {
        mockMvc.perform(get("/conversations"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vélo enfant")))
                .andExpect(content().string(containsString("1 nouveau")));
    }

    @Test
    @WithMockUser("claire")
    void laListeNAffichePasLesConversationsDesAutres() throws Exception {
        mockMvc.perform(get("/conversations"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Vélo enfant"))));
    }

    @Test
    @WithMockUser("alice")
    void ouvrirLeFilAfficheLesMessagesEtLesMarqueLus() throws Exception {
        mockMvc.perform(get("/conversations/" + conversationId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bonjour, le vélo est-il libre ?")));

        assertThat(conversationRepository.compterNonLus("alice")).isZero();
    }

    @Test
    @WithMockUser("claire")
    void unTiersNePeutPasOuvrirLeFil() throws Exception {
        mockMvc.perform(get("/conversations/" + conversationId)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void repondreAjouteUnMessageEtRevientAuFil() throws Exception {
        mockMvc.perform(post("/conversations/" + conversationId + "/messages").with(csrf())
                        .param("contenu", "Oui, venez samedi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/conversations/" + conversationId));

        assertThat(conversationRepository.findDetailById(conversationId).orElseThrow().getMessages()).hasSize(2);
    }

    @Test
    @WithMockUser("alice")
    void repondreParUnMessageVideSignaleUneErreur() throws Exception {
        mockMvc.perform(post("/conversations/" + conversationId + "/messages").with(csrf()).param("contenu", " "))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    @WithMockUser("claire")
    void unTiersNePeutPasRepondre() throws Exception {
        mockMvc.perform(post("/conversations/" + conversationId + "/messages").with(csrf())
                        .param("contenu", "Intrus"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("claire")
    void contacterLeDonneurDUneAnnonceOuvreUneConversation() throws Exception {
        mockMvc.perform(post("/conversations/annonces/" + velo.getId()).with(csrf())
                        .param("contenu", "Bonjour, je suis intéressée"))
                .andExpect(status().is3xxRedirection());

        assertThat(conversationRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser("claire")
    void contacterLeDonneurDUnLotOuvreUneConversation() throws Exception {
        mockMvc.perform(post("/conversations/lots/" + lot.getId()).with(csrf())
                        .param("contenu", "Le lot est-il libre ?"))
                .andExpect(status().is3xxRedirection());

        assertThat(conversationRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser("alice")
    void contacterSaPropreAnnonceRevientALAnnonceAvecUneErreur() throws Exception {
        mockMvc.perform(post("/conversations/annonces/" + velo.getId()).with(csrf()).param("contenu", "Moi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()))
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    @WithMockUser("claire")
    void laFicheDAnnonceProposeDeContacterLeDonneur() throws Exception {
        mockMvc.perform(get("/annonces/" + velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/conversations/annonces/" + velo.getId())));
    }

    @Test
    @WithMockUser("alice")
    void lAuteurNeVoitPasLeFormulaireDeContact() throws Exception {
        mockMvc.perform(get("/annonces/" + velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(not(containsString("/conversations/annonces/"))));
    }

    @Test
    void unVisiteurNeVoitPasLeFormulaireDeContact() throws Exception {
        mockMvc.perform(get("/annonces/" + velo.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/conversations/annonces/"))));
    }

    @Test
    @WithMockUser("claire")
    void laPageDUnLotProposeDeContacterLeDonneur() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("/conversations/lots/" + lot.getId())));
    }

    @Test
    @WithMockUser("alice")
    void leDonneurMarqueLeDonConclu() throws Exception {
        mockMvc.perform(post("/conversations/" + conversationId + "/statut").with(csrf())
                        .param("statut", "DONNEE"))
                .andExpect(redirectedUrl("/conversations/" + conversationId));

        assertThat(annonceRepository.findAll()).extracting(Annonce::getStatut)
                .containsOnly(StatutAnnonce.DONNEE);
    }

    @Test
    @WithMockUser("bob")
    void linteresseNePeutPasMarquerLeDon() throws Exception {
        mockMvc.perform(post("/conversations/" + conversationId + "/statut").with(csrf())
                        .param("statut", "DONNEE"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void leFilProposeLeStatutAuDonneurSeulement() throws Exception {
        mockMvc.perform(get("/conversations/" + conversationId))
                .andExpect(content().string(containsString("/conversations/" + conversationId + "/statut")));
    }

    @Test
    @WithMockUser("bob")
    void leFilNeProposePasLeStatutALInteresse() throws Exception {
        mockMvc.perform(get("/conversations/" + conversationId))
                .andExpect(content().string(not(containsString("/conversations/" + conversationId + "/statut"))));
    }
}
