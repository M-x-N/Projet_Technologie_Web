package fr.glia.technoweb.tp.echange;

import java.util.List;
import java.util.Set;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// favoris, lot et conversations de démo, insérés en dev si la BDD est vide
// déclenché une fois l'application prête : utilisateurs et annonces (autre domaine) sont alors chargés
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
class DonneesDemoEchanges {

    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceRepository annonceRepository;
    private final FavoriRepository favoriRepository;
    private final LotRepository lotRepository;
    private final ConversationRepository conversationRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void charger() {
        if (favoriRepository.count() > 0 || lotRepository.count() > 0 || conversationRepository.count() > 0) {
            return;
        }
        List<Annonce> annonces = annonceRepository.findAll();
        Utilisateur alice = utilisateur("alice");
        Utilisateur bob = utilisateur("bob");
        Utilisateur claire = utilisateur("claire");

        Annonce velo = annonce(annonces, "Vélo enfant 16 pouces");
        Annonce poussette = annonce(annonces, "Poussette compacte");
        Annonce canape = annonce(annonces, "Canapé deux places");
        Annonce ecran = annonce(annonces, "Écran 24 pouces");
        Annonce jeu = annonce(annonces, "Jeu de société complet");

        favoriRepository.saveAll(List.of(new Favori(bob, velo), new Favori(bob, canape), new Favori(claire, ecran)));

        Lot lot = lotRepository.save(
                new Lot("Affaires pour enfant", "Un vélo et une poussette à donner ensemble.", alice,
                        Set.of(velo, poussette)));

        Conversation surLot = Conversation.surLot(bob, lot);
        surLot.ajouterMessage(bob, "Bonjour, le lot est-il toujours disponible ?");
        surLot.ajouterMessage(alice, "Oui, vous pouvez passer ce week-end.");
        Conversation surAnnonce = Conversation.surAnnonce(claire, jeu);
        surAnnonce.ajouterMessage(claire, "Bonjour, pouvez-vous l'envoyer par la poste ?");
        conversationRepository.saveAll(List.of(surLot, surAnnonce));

        log.info("Échanges de démonstration chargés (favoris, lot, conversations)");
    }

    private Utilisateur utilisateur(String username) {
        return utilisateurRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst().orElseThrow();
    }

    private static Annonce annonce(List<Annonce> annonces, String titre) {
        return annonces.stream().filter(a -> a.getTitre().equals(titre)).findFirst().orElseThrow();
    }
}
