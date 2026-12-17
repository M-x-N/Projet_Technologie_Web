package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UtilisateurDetailsServiceTest {

    private final UtilisateurRepository repository = mock(UtilisateurRepository.class);
    private final UtilisateurDetailsService service = new UtilisateurDetailsService(repository);

    @Test
    void unCompteConnuDonneSonHashEtLeRoleUtilisateur() {
        when(repository.findByUsername("alice"))
                .thenReturn(Optional.of(new Utilisateur("alice", "alice@example.org", "{bcrypt}hash")));

        UserDetails details = service.loadUserByUsername("alice");

        assertThat(details.getUsername()).isEqualTo("alice");
        assertThat(details.getPassword()).isEqualTo("{bcrypt}hash");
        assertThat(details.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_USER");
    }

    @Test
    void unCompteInconnuLeveUneException() {
        when(repository.findByUsername("fantome")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("fantome"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
