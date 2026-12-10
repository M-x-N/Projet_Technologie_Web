package fr.glia.technoweb.tp.annonce;


import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
public class AnnonceRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Test
    public void annonceEnregistreeEstRelueAvecTousSesChamps() {
        ZoneGeo zone = new ZoneGeo("Clermont-Ferrand", "Auvergne-Rhône-Alpes", "France");
        Set<String> motsCles = Set.of("velo", "enfant");
        Set<ModeRemise> modesRemise = Set.of(ModeRemise.MAIN_PROPRE, ModeRemise.ENVOI);

        Annonce annonce = new Annonce("Vélo enfant", "Vélo pour enfant en bon état",Etat.BON_ETAT, zone, motsCles, modesRemise);

        Annonce annonceEnregistree = annonceRepository.saveAndFlush(annonce);
        entityManager.clear();
    }
}
