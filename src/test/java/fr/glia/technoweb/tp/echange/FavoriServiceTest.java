package fr.glia.technoweb.tp.echange;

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

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceIntrouvableException;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@WithMockUser(username = "alice")
class FavoriServiceTest {

    @Autowired
    private FavoriService favoriService;

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private Annonce canape;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(alice, "Vélo enfant"));
        canape = annonceRepository.save(annonce(alice, "Canapé"));
    }

    @AfterEach
    void nettoyer() {
        favoriRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    @Test
    void ajouterMetUneAnnonceEnFavori() {
        favoriService.ajouter("alice", velo.getId());

        assertThat(favoriRepository.existsByUtilisateurUsernameAndAnnonceId("alice", velo.getId())).isTrue();
    }

    @Test
    void ajouterDeuxFoisLaMemeAnnonceNeCreeQuUnFavori() {
        favoriService.ajouter("alice", velo.getId());
        favoriService.ajouter("alice", velo.getId());

        assertThat(favoriRepository.count()).isEqualTo(1);
    }

    @Test
    void retirerSupprimeLeFavoriEtNeFaitRienSiAbsent() {
        favoriService.ajouter("alice", velo.getId());

        favoriService.retirer("alice", velo.getId());
        favoriService.retirer("alice", velo.getId());

        assertThat(favoriRepository.count()).isZero();
    }

    @Test
    void listerRenvoieLesAnnoncesFavoritesDuPlusRecentAuPlusAncien() {
        favoriService.ajouter("alice", velo.getId());
        favoriService.ajouter("alice", canape.getId());

        assertThat(favoriService.lister("alice")).extracting(Annonce::getTitre)
                .containsExactly("Canapé", "Vélo enfant");
    }

    @Test
    void idsDesAnnoncesFavoritesServentAMarquerLesListes() {
        favoriService.ajouter("alice", velo.getId());

        assertThat(favoriService.idsDesAnnonces("alice")).containsExactly(velo.getId());
    }

    @Test
    void ajouterUneAnnonceInconnueEstRefuse() {
        assertThatThrownBy(() -> favoriService.ajouter("alice", 9999L))
                .isInstanceOf(AnnonceIntrouvableException.class);
    }

    @Test
    void unUtilisateurNeGerePasLesFavorisDUnAutre() {
        assertThatThrownBy(() -> favoriService.ajouter("bob", velo.getId()))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> favoriService.retirer("bob", velo.getId()))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> favoriService.lister("bob")).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> favoriService.idsDesAnnonces("bob")).isInstanceOf(AccessDeniedException.class);
    }
}
