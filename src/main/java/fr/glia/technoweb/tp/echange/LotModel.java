package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import com.fasterxml.jackson.annotation.JsonInclude;

import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import lombok.Getter;

// représentation HAL d'un lot : les annonces sont des liens, jamais intégrées
@Getter
@Relation(collectionRelation = "lots", itemRelation = "lot")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LotModel extends RepresentationModel<LotModel> {

    private final String titre;
    private final String description;
    private final LocalDateTime dateCreation;
    private final String donneur;
    private final StatutAnnonce statut;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    LotModel(Lot lot, boolean complet) {
        this.titre = lot.getTitre();
        this.description = lot.getDescription();
        this.dateCreation = lot.getDateCreation();
        this.donneur = lot.getDonneur().getUsername();
        // le statut dérive des annonces, chargées seulement sur le détail
        this.statut = complet ? lot.statut() : null;
    }
}
