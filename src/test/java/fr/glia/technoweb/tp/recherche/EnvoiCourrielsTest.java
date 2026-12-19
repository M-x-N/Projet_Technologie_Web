package fr.glia.technoweb.tp.recherche;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;

import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.AnnonceService;
import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.FormulaireAnnonce;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

// pas de serveur SMTP configuré dans les tests : les courriels sont écrits dans le journal
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
@WithMockUser(username = "bob")
class EnvoiCourrielsTest {

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private RechercheSauvegardeeRepository rechercheRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        rechercheRepository.save(new RechercheSauvegardee(alice, "Velos a Lyon",
                new CriteresRecherche(null, "velo", "Lyon", null, null, null)));
    }

    @AfterEach
    void nettoyer() {
        notificationRepository.deleteAll();
        rechercheRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    // désactive la préférence d'alice (le compte n'a pas encore d'écran pour la modifier)
    private void desactiverLesCourrielsDAlice() {
        jdbc.update("update utilisateur set notifications_email = false where username = 'alice'");
    }

    static FormulaireAnnonce velo(String ville) {
        FormulaireAnnonce formulaire = new FormulaireAnnonce();
        formulaire.setTitre("Velo rouge");
        formulaire.setDescription("Velo en bon etat.");
        formulaire.setEtat(Etat.BON_ETAT);
        formulaire.setVille(ville);
        formulaire.setRegion("Une region");
        formulaire.setModesRemise(Set.of(ModeRemise.MAIN_PROPRE));
        formulaire.setMotsCles("velo, rouge");
        return formulaire;
    }

    @Test
    void sansServeurLeCourrielEstJournalise(CapturedOutput journal) {
        annonceService.publier("bob", velo("Lyon"));

        assertThat(journal.getOut()).contains("Courriel pour alice@example.org");
        assertThat(journal.getOut()).contains("Velo rouge");
    }

    @Test
    void preferenceDesactiveePasDeCourriel(CapturedOutput journal) {
        desactiverLesCourrielsDAlice();
        annonceService.publier("bob", velo("Lyon"));

        assertThat(journal.getOut()).doesNotContain("Courriel pour alice@example.org");
        assertThat(notificationRepository.count()).isEqualTo(1);
    }
}
