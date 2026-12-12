package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class DonneesDemoEchangesTest {

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Test
    void leProfilDevChargeLesEchangesDeDemonstration() {
        assertThat(favoriRepository.count()).isEqualTo(3);
        assertThat(lotRepository.findAll()).singleElement()
                .satisfies(lot -> assertThat(lot.getAnnonces()).hasSize(2));
        assertThat(conversationRepository.findAll()).hasSize(2)
                .allSatisfy(conversation -> assertThat(conversation.getMessages()).isNotEmpty());
    }
}
