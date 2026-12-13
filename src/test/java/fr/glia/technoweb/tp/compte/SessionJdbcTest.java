package fr.glia.technoweb.tp.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SessionJdbcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void preparer() {
        jdbcTemplate.update("delete from spring_session");
        utilisateurRepository.save(new Utilisateur("alice", "alice@example.org",
                passwordEncoder.encode("motdepasse")));
    }

    @AfterEach
    void nettoyer() {
        utilisateurRepository.deleteAll();
        jdbcTemplate.update("delete from spring_session");
    }

    @Test
    void laSessionDUnUtilisateurConnecteEstStockeeEnBase() throws Exception {
        mockMvc.perform(formLogin().user("alice").password("motdepasse"));

        Integer sessions = jdbcTemplate.queryForObject("select count(*) from spring_session", Integer.class);
        assertThat(sessions).isEqualTo(1);
    }
}
