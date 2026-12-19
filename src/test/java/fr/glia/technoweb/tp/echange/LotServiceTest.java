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
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.annonce.ZoneGeo;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;

@SpringBootTest
@WithMockUser(username = "alice")
class LotServiceTest {

    @Autowired
    private LotService lotService;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Annonce velo;
    private Annonce poussette;
    private Annonce deBob;

    @BeforeEach
    void creerDonnees() {
        Utilisateur alice = utilisateurRepository.save(new Utilisateur("alice", "alice@example.org", "hash"));
        Utilisateur bob = utilisateurRepository.save(new Utilisateur("bob", "bob@example.org", "hash"));
        velo = annonceRepository.save(annonce(alice, "Vélo enfant"));
        poussette = annonceRepository.save(annonce(alice, "Poussette"));
        deBob = annonceRepository.save(annonce(bob, "Canapé"));
    }

    @AfterEach
    void nettoyer() {
        lotRepository.deleteAll();
        annonceRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    private static Annonce annonce(Utilisateur auteur, String titre) {
        return new Annonce(auteur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("mot"), Set.of(ModeRemise.MAIN_PROPRE));
    }

    @Test
    void creerRegroupeLesAnnoncesDuDonneur() {
        Lot lot = lotService.creer("alice", "Affaires d'enfant", "Un lot", Set.of(velo.getId(), poussette.getId()));

        Lot relu = lotService.trouver(lot.getId());
        assertThat(relu.getDonneur().getUsername()).isEqualTo("alice");
        assertThat(relu.getAnnonces()).extracting(Annonce::getTitre)
                .containsExactlyInAnyOrder("Vélo enfant", "Poussette");
    }

    @Test
    void creerRefuseUneAnnonceDUnAutreDonneur() {
        assertThatThrownBy(() -> lotService.creer("alice", "Mélange", "Lot", Set.of(velo.getId(), deBob.getId())))
                .isInstanceOf(LotInvalideException.class);
    }

    @Test
    void creerExigeAuMoinsUneAnnonce() {
        assertThatThrownBy(() -> lotService.creer("alice", "Vide", "Lot", Set.of()))
                .isInstanceOf(LotInvalideException.class);
    }

    @Test
    void creerRefuseUneAnnonceDejaDansUnLot() {
        lotService.creer("alice", "Premier", "Lot", Set.of(velo.getId()));

        assertThatThrownBy(() -> lotService.creer("alice", "Second", "Lot", Set.of(velo.getId())))
                .isInstanceOf(LotInvalideException.class);
    }

    @Test
    void creerRefuseUneAnnonceInconnue() {
        assertThatThrownBy(() -> lotService.creer("alice", "Lot", "Lot", Set.of(999_999L)))
                .isInstanceOf(LotInvalideException.class);
    }

    @Test
    void creerEstReserveAuDonneurConnecte() {
        assertThatThrownBy(() -> lotService.creer("bob", "Lot", "Lot", Set.of(deBob.getId())))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void modifierChangeLeContenuDuLot() {
        Lot lot = lotService.creer("alice", "Ancien titre", "Ancienne description", Set.of(velo.getId()));

        lotService.modifier("alice", lot.getId(), "Nouveau titre", "Nouvelle description", Set.of(poussette.getId()));

        Lot relu = lotService.trouver(lot.getId());
        assertThat(relu.getTitre()).isEqualTo("Nouveau titre");
        assertThat(relu.getAnnonces()).extracting(Annonce::getTitre).containsExactly("Poussette");
    }

    @Test
    void modifierAutoriseDeConserverSesPropresAnnonces() {
        Lot lot = lotService.creer("alice", "Titre", "Description", Set.of(velo.getId()));

        lotService.modifier("alice", lot.getId(), "Titre", "Description", Set.of(velo.getId(), poussette.getId()));

        assertThat(lotService.trouver(lot.getId()).getAnnonces()).hasSize(2);
    }

    @Test
    @WithMockUser(username = "bob")
    void modifierEstRefuseAUnAutreUtilisateur() {
        Lot lot = lotRepository.save(new Lot("Lot d'alice", "Description",
                utilisateurRepository.findByUsername("alice").orElseThrow(), Set.of(velo)));

        assertThatThrownBy(() -> lotService.modifier("bob", lot.getId(), "Pris", "Pris", Set.of(deBob.getId())))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void trouverLeveUneExceptionPourUnLotInconnu() {
        assertThatThrownBy(() -> lotService.trouver(999_999L)).isInstanceOf(LotIntrouvableException.class);
    }

    @Test
    void listerRetourneLesLotsLesPlusRecentsEnPremier() {
        lotService.creer("alice", "Premier", "Lot", Set.of(velo.getId()));
        lotService.creer("alice", "Second", "Lot", Set.of(poussette.getId()));

        assertThat(lotService.lister()).extracting(Lot::getTitre).containsExactly("Second", "Premier");
    }

    @Test
    void changerLeStatutDuLotMetAJourToutesSesAnnonces() {
        Lot lot = lotService.creer("alice", "Affaires d'enfant", "Un lot", Set.of(velo.getId(), poussette.getId()));

        lotService.changerStatut("alice", lot.getId(), StatutAnnonce.RESERVEE);

        Lot relu = lotService.trouver(lot.getId());
        assertThat(relu.getAnnonces()).extracting(Annonce::getStatut).containsOnly(StatutAnnonce.RESERVEE);
        assertThat(relu.statut()).isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    @WithMockUser(username = "bob")
    void changerLeStatutDuLotEstRefuseAUnAutreUtilisateur() {
        Lot lot = lotRepository.save(new Lot("Lot d'alice", "Description",
                utilisateurRepository.findByUsername("alice").orElseThrow(), Set.of(velo)));

        assertThatThrownBy(() -> lotService.changerStatut("bob", lot.getId(), StatutAnnonce.DONNEE))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(annonceRepository.findById(velo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutAnnonce.DISPONIBLE);
    }

    @Test
    void changerLeStatutDUnLotDejaDonneEstRefuse() {
        Lot lot = lotService.creer("alice", "Affaires d'enfant", "Un lot", Set.of(velo.getId(), poussette.getId()));
        lotService.changerStatut("alice", lot.getId(), StatutAnnonce.DONNEE);

        assertThatThrownBy(() -> lotService.changerStatut("alice", lot.getId(), StatutAnnonce.DISPONIBLE))
                .isInstanceOf(StatutLotNonModifiableException.class);
        assertThat(lotService.trouver(lot.getId()).statut()).isEqualTo(StatutAnnonce.DONNEE);
    }

    @Test
    void donnerUnLotDontUneAnnonceEstDejaDonneeDonneLesAutres() {
        Lot lot = lotService.creer("alice", "Affaires d'enfant", "Un lot", Set.of(velo.getId(), poussette.getId()));
        annonceRepository.findById(velo.getId()).ifPresent(a -> {
            org.springframework.test.util.ReflectionTestUtils.setField(a, "statut", StatutAnnonce.DONNEE);
            annonceRepository.save(a);
        });

        lotService.changerStatut("alice", lot.getId(), StatutAnnonce.DONNEE);

        assertThat(lotService.trouver(lot.getId()).statut()).isEqualTo(StatutAnnonce.DONNEE);
    }
}
