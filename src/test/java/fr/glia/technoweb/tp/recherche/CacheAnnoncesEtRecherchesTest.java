package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

// ETag (304) et Cache-Control des lectures HAL des annonces, recherches et notifications
@SpringBootTest
@AutoConfigureMockMvc
class CacheAnnoncesEtRecherchesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(bob, "Velo rouge", "Description", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Une region", "France"), Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
        RechercheSauvegardee recherche = rechercheRepository.save(new RechercheSauvegardee(alice,
                "Velos a Lyon", new CriteresRecherche(null, "velo", "Lyon", null, null, null)));
        notificationRepository.save(new Notification(recherche, velo));
    }

    @AfterEach
    void nettoyer() {
        notificationRepository.deleteAll();
        rechercheRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // première lecture : renvoie l'ETag reçu (échoue s'il n'y en a pas)
    private String etagDe(String url) throws Exception {
        String etag = mockMvc.perform(get(url).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader(HttpHeaders.ETAG);
        assertThat(etag).isNotBlank();
        return etag;
    }

    @Test
    void uneAnnonceRepond304QuandLEtagCorrespond() throws Exception {
        String etag = etagDe("/annonces/" + velo.getId());

        mockMvc.perform(get("/annonces/{id}", velo.getId())
                        .accept(MediaTypes.HAL_JSON)
                        .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());
    }

    @Test
    void laListeFiltreeEstConditionnelle() throws Exception {
        String etag = etagDe("/annonces?ville=Lyon");

        mockMvc.perform(get("/annonces?ville=Lyon")
                        .accept(MediaTypes.HAL_JSON)
                        .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());
    }

    @Test
    void lesAnnoncesSontEnCachePartage() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("public")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("max-age=")))
                .andExpect(header().string(HttpHeaders.VARY, containsString("Accept")));
    }

    @Test
    @WithMockUser(username = "alice")
    void mesRecherchesSontConditionnellesEtPrivees() throws Exception {
        String etag = etagDe("/recherches");

        mockMvc.perform(get("/recherches")
                        .accept(MediaTypes.HAL_JSON)
                        .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")));
    }

    @Test
    @WithMockUser(username = "alice")
    void lesNotificationsNeSontJamaisPartagees() throws Exception {
        mockMvc.perform(get("/notifications").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, not(containsString("public"))))
                .andExpect(header().exists(HttpHeaders.ETAG));
    }

    @Test
    @WithMockUser(username = "alice")
    void uneAnnonceVueParUnConnecteEstPrivee() throws Exception {
        mockMvc.perform(get("/annonces/{id}", velo.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, not(containsString("public"))))
                .andExpect(jsonPath("$._links.favori").exists());
    }
}
