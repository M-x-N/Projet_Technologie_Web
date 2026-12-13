package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;

@DataJpaTest
public class FavoriRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FavoriRepository favoriRepository;

    private Utilisateur utilisateur;
    private Annonce annonce;

    @BeforeEach
    void creerUtilisateurEtAnnonce() {
        utilisateur = entityManager.persist(new Utilisateur("alice", "alice@example.org", "hash"));
        annonce = entityManager.persist(new Annonce(utilisateur, "Vélo enfant", "Vélo pour enfant en bon état",
                Etat.BON_ETAT, new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
    }

    @Test
    public void favoriEnregistreEstReluAvecSesRelations() {
        Favori enregistre = favoriRepository.saveAndFlush(new Favori(utilisateur, annonce));
        entityManager.clear();

        Favori relu = favoriRepository.findById(enregistre.getId()).orElseThrow();

        assertThat(relu.getUtilisateur().getId()).isEqualTo(utilisateur.getId());
        assertThat(relu.getAnnonce().getId()).isEqualTo(annonce.getId());
        assertThat(relu.getDateAjout()).isNotNull();
    }

    @Test
    public void favoriSeRetrouveParUtilisateurEtAnnonce() {
        favoriRepository.saveAndFlush(new Favori(utilisateur, annonce));
        entityManager.clear();

        assertThat(favoriRepository.existsByUtilisateurIdAndAnnonceId(utilisateur.getId(), annonce.getId())).isTrue();
        assertThat(favoriRepository.existsByUtilisateurIdAndAnnonceId(utilisateur.getId(), annonce.getId() + 1)).isFalse();
        assertThat(favoriRepository.findByUtilisateurIdAndAnnonceId(utilisateur.getId(), annonce.getId())).isPresent();
    }

    @Test
    public void memeAnnonceEnFavoriDeuxFoisEstRefuse() {
        favoriRepository.saveAndFlush(new Favori(utilisateur, annonce));

        assertThatThrownBy(() -> favoriRepository.saveAndFlush(new Favori(utilisateur, annonce)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
