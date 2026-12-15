package fr.glia.technoweb.tp.echange;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;

class LotStatutTest {

    private static Annonce annonce(StatutAnnonce statut) {
        Annonce annonce = new Annonce(null, "Titre", "Description", Etat.BON_ETAT, null, Set.of(), Set.of());
        ReflectionTestUtils.setField(annonce, "statut", statut);
        return annonce;
    }

    private static Lot lot(StatutAnnonce... statuts) {
        Set<Annonce> annonces = new HashSet<>();
        for (StatutAnnonce statut : statuts) {
            annonces.add(annonce(statut));
        }
        return new Lot("Lot", "Description", new Utilisateur("alice", "alice@example.org", "hash"), annonces);
    }

    @Test
    void leLotEstDisponibleSiToutesSesAnnoncesLeSont() {
        assertThat(lot(StatutAnnonce.DISPONIBLE, StatutAnnonce.DISPONIBLE).statut())
                .isEqualTo(StatutAnnonce.DISPONIBLE);
    }

    @Test
    void leLotEstReserveDesQuUneAnnonceEstReservee() {
        assertThat(lot(StatutAnnonce.DISPONIBLE, StatutAnnonce.RESERVEE).statut())
                .isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    void leLotEstReserveSiUneAnnonceEstDonneeEtUneAutreNon() {
        assertThat(lot(StatutAnnonce.DONNEE, StatutAnnonce.DISPONIBLE).statut())
                .isEqualTo(StatutAnnonce.RESERVEE);
    }

    @Test
    void leLotEstDonneSiToutesSesAnnoncesLeSont() {
        assertThat(lot(StatutAnnonce.DONNEE, StatutAnnonce.DONNEE).statut()).isEqualTo(StatutAnnonce.DONNEE);
    }
}
