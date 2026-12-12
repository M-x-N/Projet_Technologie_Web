package fr.glia.technoweb.tp.annonce;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class DonneesDemoAnnoncesTest {

    @Autowired
    private AnnonceRepository annonceRepository;

    @Test
    void leProfilDevChargeLesAnnoncesDeDemonstration() {
        assertThat(annonceRepository.count()).isEqualTo(10);
    }
}
