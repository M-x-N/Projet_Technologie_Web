package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.stereotype.Service;

@SpringBootTest
@Import(SecuriteParMethodeTest.ServiceProtege.class)
class SecuriteParMethodeTest {

    @Service
    static class ServiceProtege {

        @PreAuthorize("isAuthenticated()")
        String operationReservee() {
            return "fait";
        }

        // même mécanisme que pour « seul le propriétaire modifie » : le principal est comparé à un paramètre
        @PreAuthorize("authentication.name == #proprietaire")
        String operationDuProprietaire(String proprietaire) {
            return "fait";
        }
    }

    @Autowired
    private ServiceProtege service;

    @Test
    @WithAnonymousUser
    void unAnonymeNePeutPasAppelerUneMethodeProtegee() {
        assertThatThrownBy(service::operationReservee).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(username = "alice")
    void unUtilisateurConnectePeutAppelerUneMethodeProtegee() {
        assertThat(service.operationReservee()).isEqualTo("fait");
    }

    @Test
    @WithMockUser(username = "alice")
    void seulLeProprietairePeutAppelerSaMethode() {
        assertThat(service.operationDuProprietaire("alice")).isEqualTo("fait");
        assertThatThrownBy(() -> service.operationDuProprietaire("bob")).isInstanceOf(AccessDeniedException.class);
    }
}
