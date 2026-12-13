package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

public class CriteresRechercheTest {

    @Test
    void aucunCritere() {
        CriteresRecherche criteres = CriteresRecherche.aucun();
        assertThat(criteres.texte()).isNull();
        assertThat(criteres.ville()).isNull();
        assertThat(criteres.etat()).isNull();
        assertThat(criteres.motCle()).isNull();
        assertThat(criteres.region()).isNull();
        assertThat(criteres.modeRemise()).isNull();
    }

    @Test
    void lesValeursBlanchesSontIgnorees() {
        CriteresRecherche criteres = new CriteresRecherche("  ", "", null, null, null, null);
        assertThat(criteres.texte()).isNull();
        assertThat(criteres.motCle()).isNull();
        assertThat(criteres.estVide()).isTrue();
    }

    @Test
    void lesEspacesAutourSontRetires() {
        CriteresRecherche criteres = new CriteresRecherche(null, null, " Lyon ", null, null, null);
        assertThat(criteres.ville()).isEqualTo("Lyon");
    }

    @Test
    void leMotCleEstMisEnMinuscules() {
        CriteresRecherche criteres = new CriteresRecherche(null, " Enfant ", null, null, null, null);
        assertThat(criteres.motCle()).isEqualTo("enfant");
    }
}
