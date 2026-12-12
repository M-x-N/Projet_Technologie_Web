package fr.glia.technoweb.tp.annonce;

import static fr.glia.technoweb.tp.annonce.ModeRemise.ENVOI;
import static fr.glia.technoweb.tp.annonce.ModeRemise.MAIN_PROPRE;

import java.util.List;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Annonces de démonstration, chargées au démarrage en profil dev si la base est vide.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
class DonneesDemoAnnonces implements ApplicationRunner {

    private static final String AURA = "Auvergne-Rhône-Alpes";

    private final AnnonceRepository annonceRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (annonceRepository.count() > 0) {
            return;
        }
        List<Annonce> annonces = List.of(
                annonce("Vélo enfant 16 pouces", "Vélo rouge avec petites roues, freins révisés.",
                        Etat.BON_ETAT, "Clermont-Ferrand", AURA, Set.of("velo", "enfant"), Set.of(MAIN_PROPRE)),
                annonce("Lot de livres de poche", "Une vingtaine de romans policiers.",
                        Etat.TRES_BON_ETAT, "Riom", AURA, Set.of("livre", "roman"), Set.of(MAIN_PROPRE, ENVOI)),
                annonce("Canapé deux places", "Canapé en tissu gris, à venir chercher.",
                        Etat.USE, "Lyon", AURA, Set.of("meuble", "canape"), Set.of(MAIN_PROPRE)),
                annonce("Poussette compacte", "Pliage facile, housse lavée.",
                        Etat.BON_ETAT, "Vichy", AURA, Set.of("enfant", "poussette"), Set.of(MAIN_PROPRE)),
                annonce("Écran 24 pouces", "Fonctionne, une rayure sur le pied.",
                        Etat.BON_ETAT, "Clermont-Ferrand", AURA, Set.of("informatique", "ecran"), Set.of(MAIN_PROPRE, ENVOI)),
                annonce("Lave-linge pour pièces", "Ne démarre plus, moteur en bon état.",
                        Etat.POUR_PIECES, "Issoire", AURA, Set.of("electromenager"), Set.of(MAIN_PROPRE)),
                annonce("Jeu de société complet", "Toutes les pièces, boîte un peu abîmée.",
                        Etat.TRES_BON_ETAT, "Paris", "Île-de-France", Set.of("jeu", "enfant"), Set.of(ENVOI)),
                annonce("Plants de tomates", "Une dizaine de plants à repiquer.",
                        Etat.NEUF, "Bordeaux", "Nouvelle-Aquitaine", Set.of("jardin", "plante"), Set.of(MAIN_PROPRE)),
                annonce("Manteau d'hiver taille M", "Porté deux hivers, chaud.",
                        Etat.BON_ETAT, "Grenoble", AURA, Set.of("vetement", "hiver"), Set.of(MAIN_PROPRE, ENVOI)),
                annonce("Bureau en bois", "Avec deux tiroirs, démontable.",
                        Etat.USE, "Saint-Étienne", AURA, Set.of("meuble", "bureau"), Set.of(MAIN_PROPRE)));
        annonceRepository.saveAll(annonces);
        log.info("{} annonces de démonstration chargées", annonces.size());
    }

    private static Annonce annonce(String titre, String description, Etat etat, String ville, String region,
            Set<String> motsCles, Set<ModeRemise> modesRemise) {
        return new Annonce(titre, description, etat, new ZoneGeo(ville, region, "France"), motsCles, modesRemise);
    }
}
