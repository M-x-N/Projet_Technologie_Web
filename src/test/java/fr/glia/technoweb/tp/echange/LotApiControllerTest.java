package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
class LotApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private Annonce poussette;
    private Annonce deBob;
    private Lot lot;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(alice, "Vélo enfant"));
        poussette = annonceRepository.save(annonce(alice, "Poussette"));
        deBob = annonceRepository.save(annonce(bob, "Canapé"));
        lot = lotRepository.save(new Lot("Affaires d'enfant", "Un vélo à donner", alice, Set.of(velo)));
    }

    @AfterEach
    void nettoyer() {
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    private static String json(String titre, String description, Long... annonceIds) {
        return """
                {"titre": "%s", "description": "%s", "annonceIds": %s}
                """.formatted(titre, description, java.util.Arrays.toString(annonceIds));
    }

    @Test
    void laListeDesLotsEstPubliqueEnHalAvecPagination() throws Exception {
        mockMvc.perform(get("/lots").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._embedded.lots.length()").value(1))
                .andExpect(jsonPath("$._embedded.lots[0].titre").value("Affaires d'enfant"))
                .andExpect(jsonPath("$._embedded.lots[0]._links.self.href", endsWith("/lots/" + lot.getId())))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void leDetailExposeLeStatutLeDonneurEtLesAnnoncesParLiens() throws Exception {
        mockMvc.perform(get("/lots/{id}", lot.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Affaires d'enfant"))
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"))
                .andExpect(jsonPath("$.donneur").value("alice"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/lots/" + lot.getId())))
                .andExpect(jsonPath("$._links.lots.href", endsWith("/lots")))
                .andExpect(jsonPath("$._links.item.length()").value(1))
                .andExpect(jsonPath("$._links.item[0].href", endsWith("/annonces/" + velo.getId())));
    }

    @Test
    void leDetailNExposePasLEmailDuDonneur() throws Exception {
        mockMvc.perform(get("/lots/{id}", lot.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("alice@example.org"))));
    }

    @Test
    void unLotInconnuDonneUne404() throws Exception {
        mockMvc.perform(get("/lots/{id}", 999_999).accept(MediaTypes.HAL_JSON)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser("alice")
    void creerUnLotRenvoie201AvecSonUrl() throws Exception {
        mockMvc.perform(post("/lots").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content(json("Pour bébé", "Une poussette", poussette.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/lots/")))
                .andExpect(jsonPath("$.titre").value("Pour bébé"));

        assertThat(lotRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser("alice")
    void creerAvecUneAnnonceDUnAutreRenvoie422() throws Exception {
        mockMvc.perform(post("/lots").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content(json("Mélange", "Lot", deBob.getId())))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser("alice")
    void creerSansTitreRenvoie400() throws Exception {
        mockMvc.perform(post("/lots").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content(json("", "Lot", poussette.getId())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void creerSansConnexionRenvoie401() throws Exception {
        mockMvc.perform(post("/lots").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content(json("T", "D", poussette.getId())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser("alice")
    void leDonneurModifieSonLot() throws Exception {
        mockMvc.perform(put("/lots/{id}", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON)
                        .content(json("Nouveau titre", "Nouvelle description", velo.getId(), poussette.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Nouveau titre"))
                .andExpect(jsonPath("$._links.item.length()").value(2));
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNePeutPasModifierLeLot() throws Exception {
        mockMvc.perform(put("/lots/{id}", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content(json("Pris", "Pris", deBob.getId())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void leDonneurChangeLeStatutEnHal() throws Exception {
        mockMvc.perform(put("/lots/{id}/statut", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content("{\"statut\":\"DONNEE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DONNEE"));
    }

    @Test
    @WithMockUser("bob")
    void unAutreNePeutPasChangerLeStatutEnHal() throws Exception {
        mockMvc.perform(put("/lots/{id}/statut", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content("{\"statut\":\"DONNEE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void unStatutAbsentRenvoie400() throws Exception {
        mockMvc.perform(put("/lots/{id}/statut", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser("alice")
    void changerLeStatutDUnLotDejaDonneRenvoie409() throws Exception {
        mockMvc.perform(put("/lots/{id}/statut", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content("{\"statut\":\"DONNEE\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/lots/{id}/statut", lot.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON).content("{\"statut\":\"DISPONIBLE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void lesLiensItemDUnLotSontTriesParIdentifiant() throws Exception {
        Utilisateur alice = utilisateurRepository.findByUsername("alice").orElseThrow();
        Set<Annonce> annonces = new java.util.HashSet<>();
        for (int i = 0; i < 8; i++) {
            annonces.add(annonceRepository.save(annonce(alice, "Objet " + i)));
        }
        Lot grand = lotRepository.save(new Lot("Grand lot", "Beaucoup d'objets", alice, annonces));

        String corps = mockMvc.perform(get("/lots/{id}", grand.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        java.util.List<Long> ids = new java.util.ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"item\":\\[(.*?)\\]").matcher(corps);
        assertThat(m.find()).isTrue();
        java.util.regex.Matcher h = java.util.regex.Pattern.compile("/annonces/(\\d+)").matcher(m.group(1));
        while (h.find()) {
            ids.add(Long.valueOf(h.group(1)));
        }
        assertThat(ids).hasSize(8).isSorted();
    }
}
