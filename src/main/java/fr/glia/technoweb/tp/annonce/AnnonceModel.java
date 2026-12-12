package fr.glia.technoweb.tp.annonce;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

/**
 * Représentation JSON/HAL d'une annonce. L'annonce est identifiée par son lien
 * "self", pas par son id. Dans une collection, la représentation est résumée
 * (sans mots-clés ni modes de remise) : le lien "self" mène à la version complète.
 */
@Getter
@Relation(collectionRelation = "annonces", itemRelation = "annonce")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnnonceModel extends RepresentationModel<AnnonceModel> {

    private final String titre;
    private final String description;
    private final LocalDateTime datePublication;
    private final Etat etat;
    private final StatutAnnonce statut;
    private final ZoneGeo zone;
    private final Set<String> motsCles;
    private final Set<ModeRemise> modesRemise;

    /** Non privé : linkTo(methodOn(...)) crée un proxy de ce type pour construire les liens. */
    AnnonceModel(Annonce annonce, boolean complet) {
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
