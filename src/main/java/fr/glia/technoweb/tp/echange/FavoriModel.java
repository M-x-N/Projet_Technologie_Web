package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import lombok.Getter;

// un favori : la date d'ajout, l'annonce est atteinte par le lien « annonce »
@Getter
@Relation(collectionRelation = "favoris", itemRelation = "favori")
public class FavoriModel extends RepresentationModel<FavoriModel> {

    private final LocalDateTime dateAjout;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    FavoriModel(Favori favori) {
        this.dateAjout = favori.getDateAjout();
    }
}
