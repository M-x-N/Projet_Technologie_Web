package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
public class UtilisateurRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Test
    public void utilisateurEnregistreEstReluAvecTousSesChamps() {
        Utilisateur utilisateur = new Utilisateur("alice", "alice@example.org", "{bcrypt}hash");

        Utilisateur enregistre = utilisateurRepository.saveAndFlush(utilisateur);
        entityManager.clear();

        Utilisateur relu = utilisateurRepository.findById(enregistre.getId()).orElseThrow();

        assertThat(relu.getUsername()).isEqualTo("alice");
        assertThat(relu.getEmail()).isEqualTo("alice@example.org");
        assertThat(relu.getPasswordHash()).isEqualTo("{bcrypt}hash");
        assertThat(relu.isNotificationsEmail()).isTrue();
    }

    @Test
    public void utilisateurSeRetrouveParSonEmail() {
        utilisateurRepository.saveAndFlush(new Utilisateur("alice", "alice@example.org", "hash"));
        entityManager.clear();

        assertThat(utilisateurRepository.findByEmail("alice@example.org")).isPresent();
        assertThat(utilisateurRepository.findByEmail("inconnu@example.org")).isEmpty();
        assertThat(utilisateurRepository.existsByEmail("alice@example.org")).isTrue();
        assertThat(utilisateurRepository.existsByEmail("inconnu@example.org")).isFalse();
    }

    @Test
    public void emailDejaUtiliseEstRefuse() {
        utilisateurRepository.saveAndFlush(new Utilisateur("alice", "alice@example.org", "hash"));

        assertThatThrownBy(() -> utilisateurRepository
                .saveAndFlush(new Utilisateur("alice2", "alice@example.org", "hash")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void usernameDejaUtiliseEstRefuse() {
        utilisateurRepository.saveAndFlush(new Utilisateur("alice", "alice@example.org", "hash"));

        assertThatThrownBy(() -> utilisateurRepository
                .saveAndFlush(new Utilisateur("alice", "autre@example.org", "hash")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
