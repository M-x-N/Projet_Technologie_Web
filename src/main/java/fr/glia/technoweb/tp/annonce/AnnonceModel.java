package fr.glia.technoweb.tp.annonce;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

/**
 * Représentation HAL d'une annonce. Pas d'id exposé, on passe par le lien self.
 * Dans les listes on renvoie une version résumée (sans les collections).
 */
@Getter
@Relation(collectionRelation = "annonces", itemRelation = "annonce")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnnonceModel extends RepresentationModel<AnnonceModel> {

    private final String auteur;
    private final String titre;
    private final String description;
    private final LocalDateTime datePublication;
    private final Etat etat;
    private final StatutAnnonce statut;
    private final ZoneGeo zone;
    private final Set<String> motsCles;
    private final Set<ModeRemise> modesRemise;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    AnnonceModel(Annonce annonce, boolean complet) {
        // l'auteur n'est chargé que sur le détail (association lazy)
        this.auteur = complet ? annonce.getAuteur().getUsername() : null;
        this.titre = annonce.getTitre();
        this.description = annonce.getDescription();
        this.datePublication = annonce.getDatePublication();
        this.etat = annonce.getEtat();
        this.statut = annonce.getStatut();
        this.zone = annonce.getZone();
        this.motsCles = complet ? Set.copyOf(annonce.getMotsCles()) : null;
        this.modesRemise = complet ? Set.copyOf(annonce.getModesRemise()) : null;
    }

    static AnnonceModel resume(Annonce annonce) {
        return new AnnonceModel(annonce, false);
    }

    static AnnonceModel complet(Annonce annonce) {
        return new AnnonceModel(annonce, true);
    }
}
