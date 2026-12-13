package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import fr.glia.technoweb.tp.compte.Utilisateur;

// @DataJpaTest ne charge que la couche JPA : on ajoute le service à la main
@DataJpaTest
@Import(AnnonceService.class)
public class AnnonceRechercheTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AnnonceService service;

    @BeforeEach
    void creerAnnonces() {
        Utilisateur auteur = entityManager.persist(new Utilisateur("alice", "alice@example.org", "hash"));
        ZoneGeo lyon = new ZoneGeo("Lyon", "AURA", "France");
        entityManager.persist(new Annonce(auteur, "Vélo enfant", "rouge", Etat.BON_ETAT, lyon,
                Set.of("velo", "enfant"), Set.of(ModeRemise.MAIN_PROPRE)));
        entityManager.persist(new Annonce(auteur, "Canapé", "tissu gris", Etat.USE, lyon,
                Set.of("meuble"), Set.of(ModeRemise.MAIN_PROPRE, ModeRemise.ENVOI)));
        entityManager.persist(new Annonce(auteur, "Écran", "24 pouces", Etat.BON_ETAT,
                new ZoneGeo("Paris", "IDF", "France"), Set.of("informatique"), Set.of(ModeRemise.ENVOI)));
        entityManager.flush();
        entityManager.clear();
    }

    // titres des annonces trouvées (première page)
    private List<String> titres(CriteresRecherche criteres) {
        return service.rechercher(criteres, 0).map(Annonce::getTitre).getContent();
    }

    @Test
    void sansCritereToutesLesAnnoncesSontRenvoyees() {
        assertThat(titres(CriteresRecherche.aucun()))
                .containsExactlyInAnyOrder("Vélo enfant", "Canapé", "Écran");
    }

    @Test
    void texteTrouveLeTitreSansTenirCompteDeLaCasse() {
        assertThat(titres(new CriteresRecherche("CANAPÉ", null, null, null, null, null)))
                .containsExactly("Canapé");
    }

    @Test
    void texteTrouveLaDescription() {
        assertThat(titres(new CriteresRecherche("gris", null, null, null, null, null)))
                .containsExactly("Canapé");
    }

    @Test
    void motCleEstNormalise() {
        assertThat(titres(new CriteresRecherche(null, " Enfant ", null, null, null, null)))
                .containsExactly("Vélo enfant");
    }

    @Test
    void villeSansTenirCompteDeLaCasse() {
        assertThat(titres(new CriteresRecherche(null, null, "lyon", null, null, null)))
                .containsExactlyInAnyOrder("Vélo enfant", "Canapé");
    }

    @Test
    void modeRemiseParmiPlusieurs() {
        assertThat(titres(new CriteresRecherche(null, null, null, null, null, ModeRemise.ENVOI)))
                .containsExactlyInAnyOrder("Canapé", "Écran");
    }

    @Test
    void criteresCombines() {
        assertThat(titres(new CriteresRecherche(null, null, "lyon", null, Etat.BON_ETAT, null)))
                .containsExactly("Vélo enfant");
    }

    @Test
    void criteresSansResultatCommun() {
        assertThat(titres(new CriteresRecherche(null, null, "Paris", null, Etat.USE, null)))
                .isEmpty();
    }
}
