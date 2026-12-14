package fr.glia.technoweb.tp;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FeuilleDeStyleTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void lesFeuillesDeStyleSontServiesSansEtreConnecte() throws Exception {
        for (String css : new String[] { "/css/pico.classless.min.css", "/css/app.css" }) {
            mockMvc.perform(get(css))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/css"));
        }
    }

    @Test
    void lesPagesChargentLaFeuilleDeStyle() throws Exception {
        mockMvc.perform(get("/annonces").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/css/pico.classless.min.css")))
                .andExpect(content().string(containsString("/css/app.css")));
    }
}
