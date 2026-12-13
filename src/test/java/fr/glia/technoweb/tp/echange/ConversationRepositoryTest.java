package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;

@DataJpaTest
public class ConversationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ConversationRepository conversationRepository;

    private Utilisateur donneur;
    private Utilisateur interesse;
    private Annonce annonce;
    private Annonce autreAnnonce;
    private Lot lot;

    @BeforeEach
    void creerDonneesDeBase() {
        donneur = entityManager.persist(new Utilisateur("alice", "alice@example.org", "hash"));
        interesse = entityManager.persist(new Utilisateur("bob", "bob@example.org", "hash"));
        annonce = entityManager.persist(nouvelleAnnonce("Vélo enfant"));
        autreAnnonce = entityManager.persist(nouvelleAnnonce("Casque enfant"));
        lot = entityManager.persist(new Lot("Équipement vélo", "Vélo et casque", donneur, Set.of(autreAnnonce)));
    }

    @Test
    public void conversationSurAnnonceEstRelueAvecSesMessagesDansLOrdre() {
        Conversation conversation = Conversation.surAnnonce(interesse, annonce);
        conversation.ajouterMessage(interesse, "Bonjour, le vélo est-il toujours disponible ?");
        conversation.ajouterMessage(donneur, "Oui, il est toujours là.");

        Conversation enregistree = conversationRepository.saveAndFlush(conversation);
        entityManager.clear();

        Conversation relue = conversationRepository.findById(enregistree.getId()).orElseThrow();

        assertThat(relue.getDateCreation()).isNotNull();
        assertThat(relue.getInteresse().getId()).isEqualTo(interesse.getId());
        assertThat(relue.getAnnonce().getId()).isEqualTo(annonce.getId());
        assertThat(relue.getLot()).isNull();
        assertThat(relue.getMessages()).extracting(Message::getContenu)
                .containsExactly("Bonjour, le vélo est-il toujours disponible ?", "Oui, il est toujours là.");
        assertThat(relue.getMessages()).extracting(m -> m.getExpediteur().getId())
                .containsExactly(interesse.getId(), donneur.getId());
        assertThat(relue.getMessages()).allSatisfy(m -> {
            assertThat(m.getDateEnvoi()).isNotNull();
            assertThat(m.isLu()).isFalse();
        });
    }

    @Test
    public void conversationSurLotNeReferencePasD_annonce() {
        Conversation enregistree = conversationRepository.saveAndFlush(Conversation.surLot(interesse, lot));
        entityManager.clear();

        Conversation relue = conversationRepository.findById(enregistree.getId()).orElseThrow();

        assertThat(relue.getLot().getId()).isEqualTo(lot.getId());
        assertThat(relue.getAnnonce()).isNull();
    }

    @Test
    public void conversationSeRetrouveParInteresseEtAnnonceOuLot() {
        conversationRepository.save(Conversation.surAnnonce(interesse, annonce));
        conversationRepository.saveAndFlush(Conversation.surLot(interesse, lot));
        entityManager.clear();

        assertThat(conversationRepository.findByInteresseIdAndAnnonceId(interesse.getId(), annonce.getId())).isPresent();
        assertThat(conversationRepository.findByInteresseIdAndAnnonceId(interesse.getId(), autreAnnonce.getId())).isEmpty();
        assertThat(conversationRepository.findByInteresseIdAndLotId(interesse.getId(), lot.getId())).isPresent();
        assertThat(conversationRepository.findByInteresseIdAndLotId(donneur.getId(), lot.getId())).isEmpty();
    }

    @Test
    public void deuxConversationsPourLeMemeCoupleSontRefusees() {
        conversationRepository.saveAndFlush(Conversation.surAnnonce(interesse, annonce));

        assertThatThrownBy(() -> conversationRepository.saveAndFlush(Conversation.surAnnonce(interesse, annonce)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void conversationSansAnnonceNiLotEstRefuseParLaBase() {
        // insertion SQL directe : les fabriques empêchent déjà ce cas côté code
        assertThatThrownBy(() -> {
            entityManager.getEntityManager()
                    .createNativeQuery("insert into conversation (version, date_creation, interesse_id) values (0, now(), ?)")
                    .setParameter(1, interesse.getId())
                    .executeUpdate();
            entityManager.flush();
        }).rootCause()
                // 23513 : violation de contrainte CHECK (code SQLSTATE standard)
                .hasFieldOrPropertyWithValue("SQLState", "23513");
    }

    private Annonce nouvelleAnnonce(String titre) {
        return new Annonce(donneur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("enfant"), Set.of(ModeRemise.MAIN_PROPRE));
    }
}
