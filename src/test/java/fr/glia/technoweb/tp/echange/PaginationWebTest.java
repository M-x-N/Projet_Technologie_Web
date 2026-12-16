package fr.glia.technoweb.tp.echange;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

// pages web des lots, favoris et conversations : 20 éléments par page, du plus récent au plus ancien
@SpringBootTest
@AutoConfigureMockMvc
class PaginationWebTest {

    private static final int TOTAL = 21;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        for (int i = 1; i <= TOTAL; i++) {
            String numero = "%02d".formatted(i);
            Annonce annonce = annonceRepository.save(new Annonce(alice, "Objet " + numero, "Description",
                    Etat.BON_ETAT, new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                    Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE)));
            lotRepository.save(new Lot("Lot " + numero, "Description", alice, Set.of(annonce)));
            favoriRepository.save(new Favori(bob, annonce));
            Conversation conversation = Conversation.surAnnonce(bob, annonce);
            conversation.ajouterMessage(bob, "Bonjour " + numero);
            conversationRepository.save(conversation);
        }
    }

    @AfterEach
    void nettoyer() {
        conversationRepository.deleteAll();
        favoriRepository.deleteAll();
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void laPremierePageDesLotsContientLesPlusRecentsEtUnLienSuivant() throws Exception {
        mockMvc.perform(get("/lots").accept("text/html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lot 21")))
                .andExpect(content().string(not(containsString("Lot 01"))))
                .andExpect(content().string(containsString("page=1")))
                .andExpect(content().string(containsString("Page 1 sur 2")));
    }

    @Test
    void laSecondePageDesLotsContientLePlusAncienEtUnLienPrecedent() throws Exception {
        mockMvc.perform(get("/lots").param("page", "1").accept("text/html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lot 01")))
                .andExpect(content().string(not(containsString("Lot 21"))))
                .andExpect(content().string(containsString("Précédents")));
    }

    @Test
    @WithMockUser(username = "bob")
    void lesFavorisSontPagines() throws Exception {
        mockMvc.perform(get("/favoris").accept("text/html"))
                .andExpect(content().string(containsString("Objet 21")))
                .andExpect(content().string(not(containsString("Objet 01"))))
                .andExpect(content().string(containsString("page=1")));
        mockMvc.perform(get("/favoris").param("page", "1").accept("text/html"))
                .andExpect(content().string(containsString("Objet 01")))
                .andExpect(content().string(not(containsString("Objet 21"))));
    }

    @Test
    @WithMockUser(username = "alice")
    void lesConversationsSontPaginees() throws Exception {
        mockMvc.perform(get("/conversations").accept("text/html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Objet 21")))
                .andExpect(content().string(not(containsString("Objet 01"))))
                .andExpect(content().string(containsString("page=1")));
    }

    @Test
    @WithMockUser(username = "alice")
    void laSecondePageDesConversationsIndiqueLesMessagesNonLus() throws Exception {
        mockMvc.perform(get("/conversations").param("page", "1").accept("text/html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Objet 01")))
                .andExpect(content().string(containsString("1 nouveau")));
    }
}
