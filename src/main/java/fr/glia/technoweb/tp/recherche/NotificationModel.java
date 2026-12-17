package fr.glia.technoweb.tp.recherche;

import java.time.LocalDateTime;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import lombok.Getter;

// représentation HAL d'une notification : l'annonce et la recherche sont aussi des liens
@Getter
@Relation(collectionRelation = "notifications", itemRelation = "notification")
public class NotificationModel extends RepresentationModel<NotificationModel> {

    private final String titreAnnonce;
    private final String nomRecherche;
    private final boolean lue;
    private final LocalDateTime dateCreation;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    NotificationModel(Notification notification) {
        this.titreAnnonce = notification.getAnnonce().getTitre();
        this.nomRecherche = notification.getRecherche().getNom();
        this.lue = notification.isLue();
        this.dateCreation = notification.getDateCreation();
    }
}
