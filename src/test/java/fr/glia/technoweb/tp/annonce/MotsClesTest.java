package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MotsClesTest {

    @Test
    void laSaisieEstNormalisee() {
        assertThat(MotsCles.depuisSaisie("Vélo,  ENFANT , vélo,, "))
                .containsExactly("vélo", "enfant");
    }

    @Test
    void uneSaisieVideOuAbsenteDonneAucunMotCle() {
        assertThat(MotsCles.depuisSaisie(null)).isEmpty();
        assertThat(MotsCles.depuisSaisie(" , ,")).isEmpty();
    }
}
