package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class InscriptionServiceTest {

    private UtilisateurRepository repository;
    private PasswordEncoder encodeur;
    private InscriptionService service;

    @BeforeEach
    void preparer() {
        repository = mock(UtilisateurRepository.class);
        encodeur = mock(PasswordEncoder.class);
        when(encodeur.encode("motdepasse")).thenReturn("{hash}motdepasse");
        when(repository.save(any(Utilisateur.class))).thenAnswer(appel -> appel.getArgument(0));
        service = new InscriptionService(repository, encodeur);
    }

    private static FormulaireInscription formulaire(String username, String email) {
        FormulaireInscription formulaire = new FormulaireInscription();
        formulaire.setUsername(username);
        formulaire.setEmail(email);
        formulaire.setMotDePasse("motdepasse");
        formulaire.setConfirmation("motdepasse");
        return formulaire;
    }

    @Test
    void lePseudoEstDebarrasseDesEspaces() {
        Utilisateur cree = service.inscrire(formulaire("  alice  ", "alice@example.org"));

        assertThat(cree.getUsername()).isEqualTo("alice");
    }

    @Test
    void lEmailEstNormaliseEnMinuscules() {
        Utilisateur cree = service.inscrire(formulaire("alice", " Alice@Example.ORG "));

        assertThat(cree.getEmail()).isEqualTo("alice@example.org");
    }

    @Test
    void seulLeHashDuMotDePasseEstConserve() {
        Utilisateur cree = service.inscrire(formulaire("alice", "alice@example.org"));

        assertThat(cree.getPasswordHash()).isEqualTo("{hash}motdepasse");
    }

    @Test
    void unPseudoDejaPrisEstRefuseSansEnregistrement() {
        when(repository.existsByUsername("alice")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(formulaire("alice", "alice@example.org")))
                .isInstanceOfSatisfying(CompteDejaExistantException.class,
                        e -> assertThat(e.getChamp()).isEqualTo("username"));
        verify(repository, never()).save(any());
    }

    @Test
    void unEmailDejaPrisEstRefuseMemeAvecUneCasseDifferente() {
        when(repository.existsByEmail("alice@example.org")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(formulaire("alice", "ALICE@example.org")))
                .isInstanceOfSatisfying(CompteDejaExistantException.class,
                        e -> assertThat(e.getChamp()).isEqualTo("email"));
        verify(repository, never()).save(any());
    }
}
