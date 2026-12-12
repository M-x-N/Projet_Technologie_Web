package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class DonneesDemoComptesTest {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Test
    void leProfilDevChargeLesUtilisateursDeDemonstration() {
        assertThat(utilisateurRepository.findAll()).extracting(Utilisateur::getUsername)
                .containsExactlyInAnyOrder("alice", "bob", "claire");
    }
}
