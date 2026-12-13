package fr.glia.technoweb.tp.compte;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// utilisateurs de démo, insérés au démarrage en dev si la BDD est vide
@Slf4j
@Component
@Profile("dev")
@Order(1)
@RequiredArgsConstructor
class DonneesDemoComptes implements ApplicationRunner {

    // provisoire : {noop} = mot de passe en clair (démo) haché avec BCrypt pour la
    // suite
    private static final String MOT_DE_PASSE = "{noop}motdepasse";

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        List<Utilisateur> utilisateurs = List.of(
                new Utilisateur("alice", "alice@example.org", MOT_DE_PASSE),
                new Utilisateur("bob", "bob@example.org", MOT_DE_PASSE),
                new Utilisateur("claire", "claire@example.org", MOT_DE_PASSE));
        utilisateurRepository.saveAll(utilisateurs);
        log.info("{} utilisateurs de démonstration chargés", utilisateurs.size());
    }
}
