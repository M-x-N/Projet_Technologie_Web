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
public class LotRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private LotRepository lotRepository;

    private Utilisateur donneur;
    private Annonce velo;
    private Annonce casque;

    @BeforeEach
    void creerDonneurEtAnnonces() {
        donneur = entityManager.persist(new Utilisateur("alice", "alice@example.org", "hash"));
        velo = entityManager.persist(nouvelleAnnonce("Vélo enfant"));
        casque = entityManager.persist(nouvelleAnnonce("Casque enfant"));
    }

    @Test
    public void lotEnregistreEstReluAvecSesChampsEtSesAnnonces() {
        Lot enregistre = lotRepository.saveAndFlush(
                new Lot("Équipement vélo", "Vélo et casque à donner ensemble", donneur, Set.of(velo, casque)));
        entityManager.clear();

        Lot relu = lotRepository.findById(enregistre.getId()).orElseThrow();

        assertThat(relu.getTitre()).isEqualTo("Équipement vélo");
        assertThat(relu.getDescription()).isEqualTo("Vélo et casque à donner ensemble");
        assertThat(relu.getDateCreation()).isNotNull();
        assertThat(relu.getDonneur().getId()).isEqualTo(donneur.getId());
        assertThat(relu.getAnnonces()).extracting(Annonce::getId)
                .containsExactlyInAnyOrder(velo.getId(), casque.getId());
    }

    @Test
    public void annonceDejaDansUnLotNePeutPasEtreDansUnAutre() {
        lotRepository.saveAndFlush(new Lot("Premier lot", "Description", donneur, Set.of(velo, casque)));

        assertThatThrownBy(() -> lotRepository.saveAndFlush(new Lot("Second lot", "Description", donneur, Set.of(velo))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Annonce nouvelleAnnonce(String titre) {
        return new Annonce(donneur, titre, "Description de " + titre, Etat.BON_ETAT,
                new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France"),
                Set.of("enfant"), Set.of(ModeRemise.MAIN_PROPRE));
    }
}
