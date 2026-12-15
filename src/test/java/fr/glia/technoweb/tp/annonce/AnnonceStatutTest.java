package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
class AnnonceStatutTest {

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce annonce;

    @BeforeEach
    void creerAnnonceDAlice() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        annonce = annonceRepository.save(new Annonce(alice, "Vélo", "Vélo rouge", Etat.BON_ETAT,
                new ZoneGeo("Lyon", "Auvergne-Rhône-Alpes", "France"),
                Set.of("vélo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    @WithMockUser("alice")
    void lAuteurPeutReserverSonAnnonce(){
        annonceService.changerStatut("alice", annonce.getId(), StatutAnnonce.RESERVEE);
        assertThat(annonceService.trouver(annonce.getId()).getStatut()).isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    @WithMockUser("bob")
    void unAutreUtilisateurNePeutPasChangerLeStatutDeLAnnonceDeQuelquUn(){
        assertThatThrownBy(() -> annonceService.changerStatut("bob", annonce.getId(), StatutAnnonce.RESERVEE))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(annonceService.trouver(annonce.getId()).getStatut()).isEqualTo(StatutAnnonce.DISPONIBLE);
    }

    @Test
    @WithMockUser("alice")
    void lAnnonceDonneeNePeutPlusChangerDeStatut(){
        annonceService.changerStatut("alice", annonce.getId(), StatutAnnonce.DONNEE);
        assertThatThrownBy(() -> annonceService.changerStatut("alice", annonce.getId(), StatutAnnonce.RESERVEE))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @WithMockUser("alice")
    void ChangerLeStatutDUneAnnonceInexistanteEchoue(){
        assertThatThrownBy(() -> annonceService.changerStatut("alice", 999L, StatutAnnonce.RESERVEE))
                .isInstanceOf(AnnonceIntrouvableException.class);
    }
}
