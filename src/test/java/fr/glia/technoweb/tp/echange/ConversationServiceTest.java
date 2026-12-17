package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceIntrouvableException;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@WithMockUser(username = "bob")
class ConversationServiceTest {

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur alice;
    private Annonce velo;
    private Lot lot;

    @BeforeEach
    void creerDonnees() {
        alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        utilisateurRepository.save(new Utilisateur("claire", "claire@example.org", "hash"));
        velo = annonceRepository.save(new Annonce(alice, "Vélo enfant", "Description", Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("velo"), Set.of(ModeRemise.MAIN_PROPRE)));
        lot = lotRepository.save(new Lot("Affaires d'enfant", "Un lot", alice, Set.of(velo)));
    }

    @AfterEach
    void nettoyer() {
        conversationRepository.deleteAll();
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void ouvrirSurAnnonceCreeLaConversationAvecUnPremierMessage() {
        Conversation conversation = conversationService.ouvrirSurAnnonce("bob", velo.getId(), "Bonjour !");

        Conversation relue = conversationService.consulter("bob", conversation.getId());
        assertThat(relue.getInteresse().getUsername()).isEqualTo("bob");
        assertThat(relue.getAnnonce().getId()).isEqualTo(velo.getId());
        assertThat(relue.getMessages()).extracting(Message::getContenu).containsExactly("Bonjour !");
    }

    @Test
    void ouvrirSurLotCreeLaConversation() {
        Conversation conversation = conversationService.ouvrirSurLot("bob", lot.getId(), "Le lot est-il libre ?");

        Conversation relue = conversationService.consulter("bob", conversation.getId());
        assertThat(relue.getLot().getId()).isEqualTo(lot.getId());
    }

    @Test
    void ouvrirDeuxFoisReutiliseLaConversation() {
        Conversation premiere = conversationService.ouvrirSurAnnonce("bob", velo.getId(), "Bonjour");
        Conversation seconde = conversationService.ouvrirSurAnnonce("bob", velo.getId(), "Une précision");

        assertThat(seconde.getId()).isEqualTo(premiere.getId());
        assertThat(conversationService.consulter("bob", premiere.getId()).getMessages()).hasSize(2);
    }

    @Test
    @WithMockUser(username = "alice")
    void ouvrirSurSaPropreAnnonceEstRefuse() {
        assertThatThrownBy(() -> conversationService.ouvrirSurAnnonce("alice", velo.getId(), "Moi"))
                .isInstanceOf(ConversationInvalideException.class);
    }

    @Test
    @WithMockUser(username = "alice")
    void ouvrirSurSonPropreLotEstRefuse() {
        assertThatThrownBy(() -> conversationService.ouvrirSurLot("alice", lot.getId(), "Moi"))
                .isInstanceOf(ConversationInvalideException.class);
    }

    @Test
    void ouvrirExigeUnMessage() {
        assertThatThrownBy(() -> conversationService.ouvrirSurAnnonce("bob", velo.getId(), "   "))
                .isInstanceOf(ConversationInvalideException.class);
        assertThat(conversationRepository.count()).isZero();
    }

    @Test
    void ouvrirSurUneAnnonceInconnueLeveUneException() {
        assertThatThrownBy(() -> conversationService.ouvrirSurAnnonce("bob", 999_999L, "Bonjour"))
                .isInstanceOf(AnnonceIntrouvableException.class);
    }

    @Test
    void ouvrirPourUnAutreUtilisateurEstRefuse() {
        assertThatThrownBy(() -> conversationService.ouvrirSurAnnonce("claire", velo.getId(), "Bonjour"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(username = "alice")
    void leDonneurRepondDansLaConversation() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        conversationService.envoyer("alice", id, "Oui, venez samedi");

        assertThat(conversationService.consulter("alice", id).getMessages())
                .extracting(Message::getContenu).containsExactly("Bonjour", "Oui, venez samedi");
    }

    @Test
    @WithMockUser(username = "claire")
    void unTiersNePeutNiLireNiEcrire() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        assertThatThrownBy(() -> conversationService.consulter("claire", id))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> conversationService.envoyer("claire", id, "Intrus"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void envoyerUnMessageVideEstRefuse() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        assertThatThrownBy(() -> conversationService.envoyer("bob", id, ""))
                .isInstanceOf(ConversationInvalideException.class);
    }

    @Test
    void consulterUneConversationInconnueLeveUneException() {
        assertThatThrownBy(() -> conversationService.consulter("bob", 999_999L))
                .isInstanceOf(ConversationIntrouvableException.class);
    }

    @Test
    @WithMockUser(username = "alice")
    void consulterMarqueLusLesMessagesDeLAutre() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        assertThat(conversationService.nonLus("alice")).isEqualTo(1);
        conversationService.consulter("alice", id);

        assertThat(conversationService.nonLus("alice")).isZero();
    }

    @Test
    void sesPropresMessagesNeSontPasNonLusPourSoi() {
        conversationRepository.save(conversationDeBob());

        assertThat(conversationService.nonLus("bob")).isZero();
    }

    @Test
    @WithMockUser(username = "alice")
    void listerRetourneLesConversationsOuOnParticipe() {
        conversationRepository.save(conversationDeBob());
        Conversation surLot = Conversation.surLot(
                utilisateurRepository.findByUsername("claire").orElseThrow(), lot);
        surLot.ajouterMessage(surLot.getInteresse(), "Pour le lot");
        conversationRepository.save(surLot);

        assertThat(conversationService.lister("alice")).hasSize(2);
    }

    @Test
    void listerRetourneLesConversationsDeLInteresse() {
        conversationRepository.save(conversationDeBob());

        assertThat(conversationService.lister("bob")).hasSize(1);
    }

    @Test
    @WithMockUser(username = "claire")
    void listerNeRetournePasLesConversationsDesAutres() {
        conversationRepository.save(conversationDeBob());

        assertThat(conversationService.lister("claire")).isEmpty();
    }

    private Conversation conversationDeBob() {
        Utilisateur bob = utilisateurRepository.findByUsername("bob").orElseThrow();
        Conversation conversation = Conversation.surAnnonce(bob, velo);
        conversation.ajouterMessage(bob, "Bonjour");
        return conversation;
    }

    @Test
    @WithMockUser(username = "alice")
    void leDonneurMarqueLeDonConclu() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        conversationService.changerStatutDuDon("alice", id, StatutAnnonce.DONNEE);

        assertThat(annonceRepository.findById(velo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutAnnonce.DONNEE);
    }

    @Test
    @WithMockUser(username = "alice")
    void surUneConversationDeLotLeStatutGagneToutesLesAnnonces() {
        Long id = conversationRepository.save(Conversation.surLot(
                utilisateurRepository.findByUsername("bob").orElseThrow(), lot)).getId();

        conversationService.changerStatutDuDon("alice", id, StatutAnnonce.RESERVEE);

        assertThat(annonceRepository.findById(velo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    void linteresseNePeutPasChangerLeStatutDuDon() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        assertThatThrownBy(() -> conversationService.changerStatutDuDon("bob", id, StatutAnnonce.DONNEE))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(annonceRepository.findById(velo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutAnnonce.DISPONIBLE);
    }

    @Test
    @WithMockUser(username = "claire")
    void unTiersNePeutPasChangerLeStatutDuDon() {
        Long id = conversationRepository.save(conversationDeBob()).getId();

        assertThatThrownBy(() -> conversationService.changerStatutDuDon("claire", id, StatutAnnonce.DONNEE))
                .isInstanceOf(AccessDeniedException.class);
    }
}
