package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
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
class LotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur alice;
    private Annonce velo;
    private Annonce poussette;
    private Annonce deBob;
    private Lot lot;

    @BeforeEach
    void creerDonnees() {
        alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(alice, "Vélo enfant"));
        poussette = annonceRepository.save(annonce(alice, "Poussette"));
        deBob = annonceRepository.save(annonce(bob, "Canapé de Bob"));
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

    @Test
    void laListeDesLotsEstPublique() throws Exception {
        mockMvc.perform(get("/lots").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Affaires d&#39;enfant")));
    }

    @Test
    void laPageDUnLotAfficheSesAnnoncesEtSonStatut() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vélo enfant")))
                .andExpect(content().string(containsString("Disponible")));
    }

    @Test
    void unLotInconnuDonneUne404() throws Exception {
        mockMvc.perform(get("/lots/999999").accept(MediaType.TEXT_HTML)).andExpect(status().isNotFound());
    }

    @Test
    void leFormulaireDeCreationExigeUneConnexion() throws Exception {
        mockMvc.perform(get("/lots/nouveau")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser("alice")
    void leFormulaireProposeLesAnnoncesLibresDuDonneur() throws Exception {
        mockMvc.perform(get("/lots/nouveau"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Poussette")))
                .andExpect(content().string(not(containsString("Canapé de Bob"))))
                .andExpect(content().string(not(containsString("Vélo enfant"))));
    }

    @Test
    @WithMockUser("alice")
    void creerUnLotRedirigeVersSaPage() throws Exception {
        mockMvc.perform(post("/lots").with(csrf())
                        .param("titre", "Pour bébé").param("description", "Une poussette")
                        .param("annonceIds", poussette.getId().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(lotRepository.findAll()).extracting(Lot::getTitre).contains("Pour bébé");
    }

    @Test
    @WithMockUser("alice")
    void creerSansTitreReaffichageLeFormulaire() throws Exception {
        mockMvc.perform(post("/lots").with(csrf())
                        .param("titre", "").param("description", "Une poussette")
                        .param("annonceIds", poussette.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Le titre est obligatoire")));

        assertThat(lotRepository.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser("alice")
    void creerAvecUneAnnonceDUnAutreAfficheUneErreur() throws Exception {
        mockMvc.perform(post("/lots").with(csrf())
                        .param("titre", "Mélange").param("description", "Lot")
                        .param("annonceIds", deBob.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne regroupe que des annonces de son donneur")));

        assertThat(lotRepository.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser("alice")
    void creerSansJetonCsrfEstRefuse() throws Exception {
        mockMvc.perform(post("/lots").param("titre", "T").param("description", "D"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void leDonneurPeutOuvrirLeFormulaireDEdition() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId() + "/edition"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vélo enfant")))
                .andExpect(content().string(containsString("Poussette")));
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNePeutPasEditerLeLot() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId() + "/edition")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void leDonneurModifieSonLot() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId()).with(csrf())
                        .param("titre", "Nouveau titre").param("description", "Nouvelle description")
                        .param("annonceIds", velo.getId().toString(), poussette.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lots/" + lot.getId()));

        assertThat(lotRepository.findDetailById(lot.getId()).orElseThrow().getAnnonces()).hasSize(2);
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNePeutPasModifierLeLot() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId()).with(csrf())
                        .param("titre", "Pris").param("description", "Pris")
                        .param("annonceIds", deBob.getId().toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void lAuteurVoitLeLienPourCreerUnLotSurSonAnnonce() throws Exception {
        mockMvc.perform(get("/annonces/" + poussette.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/lots/nouveau")));
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNeVoitPasLeLienPourCreerUnLot() throws Exception {
        mockMvc.perform(get("/annonces/" + poussette.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/lots/nouveau"))));
    }

    @Test
    @WithMockUser("alice")
    void leDonneurChangeLeStatutDeSonLot() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId() + "/statut").with(csrf()).param("statut", "RESERVEE"))
                .andExpect(redirectedUrl("/lots/" + lot.getId()));

        assertThat(annonceRepository.findById(velo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNePeutPasChangerLeStatut() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId() + "/statut").with(csrf()).param("statut", "DONNEE"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void changerLeStatutSansJetonCsrfEstRefuse() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId() + "/statut").param("statut", "DONNEE"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("alice")
    void lePageDuLotProposeLesStatutsAuDonneur() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("/lots/" + lot.getId() + "/statut")));
    }

    @Test
    @WithMockUser("bob")
    void lePageDuLotNeProposePasLesStatutsAUnAutre() throws Exception {
        mockMvc.perform(get("/lots/" + lot.getId()).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(not(containsString("/lots/" + lot.getId() + "/statut"))));
    }

    @Test
    @WithMockUser("alice")
    void changerLeStatutDUnLotDejaDonneRenvoie409() throws Exception {
        mockMvc.perform(post("/lots/" + lot.getId() + "/statut").with(csrf()).param("statut", "DONNEE"))
                .andExpect(redirectedUrl("/lots/" + lot.getId()));

        mockMvc.perform(post("/lots/" + lot.getId() + "/statut").with(csrf()).param("statut", "DISPONIBLE"))
                .andExpect(status().isConflict());
    }
}
