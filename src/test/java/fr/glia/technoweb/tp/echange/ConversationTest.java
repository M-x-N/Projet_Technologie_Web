package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;

// règles de l'entité sans base de données
class ConversationTest {

    private Utilisateur alice;
    private Utilisateur bob;
    private Annonce velo;
    private Conversation conversation;

    @BeforeEach
    void preparer() {
        alice = new Utilisateur("alice", "alice@example.org", "hash");
        bob = new Utilisateur("bob", "bob@example.org", "hash");
        velo = new Annonce(alice, "Vélo", "Description", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE));
        conversation = Conversation.surAnnonce(bob, velo);
    }

    @Test
    void lesParticipantsSontLInteresseEtLeDonneur() {
        assertThat(conversation.participe("bob")).isTrue();
        assertThat(conversation.participe("alice")).isTrue();
        assertThat(conversation.participe("claire")).isFalse();
    }

    @Test
    void leDonneurEstLAuteurDeLAnnonce() {
        assertThat(conversation.getDonneur()).isSameAs(alice);
    }

    @Test
    void surUnLotLeDonneurEstCeluiDuLot() {
        Lot lot = new Lot("Lot", "Description", alice, Set.of(velo));

        assertThat(Conversation.surLot(bob, lot).getDonneur()).isSameAs(alice);
    }

    @Test
    void unMessageEstNonLuPourLAutreParticipantSeulement() {
        conversation.ajouterMessage(bob, "Bonjour");

        assertThat(conversation.nonLusPour("alice")).isEqualTo(1);
        assertThat(conversation.nonLusPour("bob")).isZero();
    }

    @Test
    void marquerLusNeToucheQueLesMessagesDeLAutre() {
        Message deBob = conversation.ajouterMessage(bob, "Bonjour");
        Message dAlice = conversation.ajouterMessage(alice, "Oui ?");

        conversation.marquerLusPour("alice");

        assertThat(deBob.isLu()).isTrue();
        assertThat(dAlice.isLu()).isFalse();
        assertThat(conversation.nonLusPour("alice")).isZero();
        assertThat(conversation.nonLusPour("bob")).isEqualTo(1);
    }

    @Test
    void leStatutDuDonSuitLAnnonce() {
        assertThat(conversation.statutDuDon()).isEqualTo(StatutAnnonce.DISPONIBLE);
        ReflectionTestUtils.setField(velo, "statut", StatutAnnonce.DONNEE);

        assertThat(conversation.statutDuDon()).isEqualTo(StatutAnnonce.DONNEE);
    }

    @Test
    void leStatutDuDonSuitLeLotPourUneConversationDeLot() {
        Lot lot = new Lot("Lot", "Description", alice, Set.of(velo));
        ReflectionTestUtils.setField(velo, "statut", StatutAnnonce.RESERVEE);

        assertThat(Conversation.surLot(bob, lot).statutDuDon()).isEqualTo(StatutAnnonce.RESERVEE);
    }
}
