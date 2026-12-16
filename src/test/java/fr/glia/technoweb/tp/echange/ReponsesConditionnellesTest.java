package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

// réponses conditionnelles (ETag / If-None-Match) et en-têtes de cache des ressources HAL
@SpringBootTest
@AutoConfigureMockMvc
class ReponsesConditionnellesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Lot lot;
    private Annonce velo;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo enfant", "Description", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE)));
        lot = lotRepository.save(new Lot("Affaires d'enfant", "Un vélo", alice, Set.of(velo)));
        favoriRepository.save(new Favori(alice, velo));
    }

    @AfterEach
    void nettoyer() {
        favoriRepository.deleteAll();
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private String etagDe(String url) throws Exception {
        String etag = mockMvc.perform(get(url).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader(HttpHeaders.ETAG);
        assertThat(etag).isNotBlank();
        return etag;
    }

    @Test
    void unLotRepondu304QuandLEtagCorrespond() throws Exception {
        String etag = etagDe("/lots/" + lot.getId());

        mockMvc.perform(get("/lots/{id}", lot.getId()).accept(MediaTypes.HAL_JSON)
                .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());
    }

    @Test
    void unLotModifieChangeDEtag() throws Exception {
        String avant = etagDe("/lots/" + lot.getId());

        Lot charge = lotRepository.findDetailById(lot.getId()).orElseThrow();
        charge.modifier("Nouveau titre", "Un vélo", Set.of(velo));
        lotRepository.save(charge);

        mockMvc.perform(get("/lots/{id}", lot.getId()).accept(MediaTypes.HAL_JSON)
                .header(HttpHeaders.IF_NONE_MATCH, avant))
                .andExpect(status().isOk());
    }

    @Test
    void laListeDesLotsEstConditionnelle() throws Exception {
        String etag = etagDe("/lots");

        mockMvc.perform(get("/lots").accept(MediaTypes.HAL_JSON).header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());
    }

    @Test
    @WithMockUser(username = "bob")
    void unProfilReserveAuxConnectesEstConditionnelEtPrive() throws Exception {
        String etag = etagDe("/utilisateurs/alice");

        mockMvc.perform(get("/utilisateurs/alice").accept(MediaTypes.HAL_JSON)
                .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")));
    }

    @Test
    void lesRessourcesPubliquesSontMisesEnCachePartage() throws Exception {
        mockMvc.perform(get("/lots/{id}", lot.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("public")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("max-age=")))
                .andExpect(header().string(HttpHeaders.VARY, containsString("Accept")));
    }

    @Test
    @WithMockUser(username = "alice")
    void lesRessourcesPriveesNeSontJamaisPartagees() throws Exception {
        String url = "/favoris/" + velo.getId();

        mockMvc.perform(get(url).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, not(containsString("public"))))
                .andExpect(header().exists(HttpHeaders.ETAG));
    }

    @Test
    @WithMockUser(username = "alice")
    void unFavoriPrivePeutEtreRevalideParEtag() throws Exception {
        String etag = etagDe("/favoris/" + velo.getId());

        mockMvc.perform(get("/favoris/{id}", velo.getId()).accept(MediaTypes.HAL_JSON)
                .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());
    }

    @Test
    void laPageHtmlNEstPasMiseEnCachePartage() throws Exception {
        mockMvc.perform(get("/lots/{id}", lot.getId()).accept("text/html"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, not(containsString("public"))));
    }

    @Test
    void uneErreurNEstPasMiseEnCache() throws Exception {
        mockMvc.perform(get("/lots/999999").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, not(containsString("public"))));
    }
}
