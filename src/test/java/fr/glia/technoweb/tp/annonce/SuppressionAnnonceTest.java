package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import fr.glia.technoweb.tp.echange.Conversation;
import fr.glia.technoweb.tp.echange.ConversationRepository;
import fr.glia.technoweb.tp.echange.Favori;
import fr.glia.technoweb.tp.echange.FavoriRepository;
import fr.glia.technoweb.tp.echange.Lot;
import fr.glia.technoweb.tp.echange.LotRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SuppressionAnnonceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    private Utilisateur alice;
    private Utilisateur bob;
    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo rouge", "Vélo en bon état", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Auvergne-Rhône-Alpes", "France"),
                Set.of("vélo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    // ordre imposé par les clés étrangères : d'abord ce qui pointe vers les annonces
    @AfterEach
    void nettoyer() {
        conversationRepository.deleteAll();
        favoriRepository.deleteAll();
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private MockHttpServletRequestBuilder suppression() {
        return post("/annonces/{id}/suppression", velo.getId()).with(csrf()).accept(MediaType.TEXT_HTML);
    }

    @Test
    @WithMockUser(username = "alice")
    void suppressionEffectuee() throws Exception {
        mockMvc.perform(suppression())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/miennes"))
                .andExpect(flash().attribute("message", "Votre annonce a été supprimée."));
        assertThat(annonceRepository.existsById(velo.getId())).isFalse();
    }

    @Test
    @WithMockUser(username = "bob")
    void suppressionNonAutorisee() throws Exception {
        mockMvc.perform(suppression())
                .andExpect(status().isForbidden());
        assertThat(annonceRepository.existsById(velo.getId())).isTrue();
    }

    @Test
    @WithMockUser(username = "alice")
    void suppressionAnnonceAvecFavori() throws Exception {
        favoriRepository.save(new Favori(bob, velo));
        mockMvc.perform(suppression())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/miennes"))
                .andExpect(flash().attribute("message", "Votre annonce a été supprimée."));
        assertThat(annonceRepository.existsById(velo.getId())).isFalse();
        assertThat(favoriRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = "alice")
    void suppressionAnnonceAvecLot() throws Exception {
        lotRepository.save(new Lot("Lot vélo", "Description", alice, Set.of(velo)));
        mockMvc.perform(suppression())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()))
                .andExpect(flash().attributeExists("erreur"));
        assertThat(annonceRepository.existsById(velo.getId())).isTrue();
    }

    @Test
    @WithMockUser(username = "alice")
    void suppressionAnnonceAvecConversation() throws Exception {
        conversationRepository.save(Conversation.surAnnonce(bob, velo));
        mockMvc.perform(suppression())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces/" + velo.getId()))
                .andExpect(flash().attributeExists("erreur"));
        assertThat(annonceRepository.existsById(velo.getId())).isTrue();
    }
}
