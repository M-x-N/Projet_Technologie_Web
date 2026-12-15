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
class AnnoncePublicationTest {

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @BeforeEach
    void creerAlice() {
        utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
    }

    @AfterEach
    void nettoyer() {
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static FormulaireAnnonce formulaire() {
        FormulaireAnnonce formulaire = new FormulaireAnnonce();
        formulaire.setTitre("  Vélo enfant ");
        formulaire.setDescription("Vélo rouge, freins révisés.");
        formulaire.setEtat(Etat.BON_ETAT);
        formulaire.setVille("Lyon");
        formulaire.setRegion("Auvergne-Rhône-Alpes");
        formulaire.setModesRemise(Set.of(ModeRemise.MAIN_PROPRE));
        formulaire.setMotsCles("Vélo, ENFANT, vélo");
        return formulaire;
    }

    @Test
    @WithMockUser("alice")
    void lAnnoncePublieeAPourAuteurLUtilisateurConnecte() {
        Annonce publiee = annonceService.publier("alice", formulaire());

        Annonce relue = annonceService.trouver(publiee.getId());
        assertThat(relue.getAuteur().getUsername()).isEqualTo("alice");
        assertThat(relue.getTitre()).isEqualTo("Vélo enfant");
        assertThat(relue.getStatut()).isEqualTo(StatutAnnonce.DISPONIBLE);
        assertThat(relue.getZone().getPays()).isEqualTo("France");
        assertThat(relue.getMotsCles()).containsExactlyInAnyOrder("vélo", "enfant");
        assertThat(relue.getDatePublication()).isNotNull();
    }

    // on ne peut pas publier au nom de quelqu'un d'autre
    @Test
    @WithMockUser("bob")
    void publierAuNomDUnAutreEstRefuse() {
        assertThatThrownBy(() -> annonceService.publier("alice", formulaire()))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(annonceRepository.count()).isZero();
    }
}
