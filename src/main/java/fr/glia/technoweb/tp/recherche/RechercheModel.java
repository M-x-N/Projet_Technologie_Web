package fr.glia.technoweb.tp.recherche;

import java.time.LocalDateTime;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import lombok.Getter;

// représentation HAL d'une recherche sauvegardée
@Getter
@Relation(collectionRelation = "recherches", itemRelation = "recherche")
public class RechercheModel extends RepresentationModel<RechercheModel> {

    private final String nom;
    private final CriteresRecherche criteres;
    private final boolean notificationsActives;
    private final LocalDateTime dateCreation;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    RechercheModel(RechercheSauvegardee recherche) {
        this.nom = recherche.getNom();
        this.criteres = recherche.criteresRecherche();
        this.notificationsActives = recherche.isNotificationsActives();
        this.dateCreation = recherche.getDateCreation();
    }
}
