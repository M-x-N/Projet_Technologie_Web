package fr.glia.technoweb.tp.annonce;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AccueilControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // cas du visiteur qui tape simplement l'adresse du site
    @Test
    void laRacineRenvoieVersLesAnnoncesSansEtreConnecte() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces"));
    }

    // après la connexion, Spring Security renvoie vers "/" par défaut
    @Test
    @WithMockUser
    void laRacineRenvoieVersLesAnnoncesUneFoisConnecte() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/annonces"));
    }
}
