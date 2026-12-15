package fr.glia.technoweb.tp.echange;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceApiController;
import fr.glia.technoweb.tp.compte.UtilisateurApiController;

@Component
class LotModelAssembler implements RepresentationModelAssembler<Lot, LotModel> {

    // version résumée, pour les listes
    @Override
    public LotModel toModel(Lot lot) {
        return ajouterLiens(new LotModel(lot, false), lot);
    }

    LotModel toCompleteModel(Lot lot) {
        LotModel model = ajouterLiens(new LotModel(lot, true), lot);
        for (Annonce annonce : lot.getAnnonces()) {
            model.add(linkTo(methodOn(AnnonceApiController.class).afficher(annonce.getId())).withRel(IanaLinkRelations.ITEM));
        }
        return model;
    }

    private LotModel ajouterLiens(LotModel model, Lot lot) {
        return model
                .add(linkTo(methodOn(LotApiController.class).afficher(lot.getId())).withSelfRel())
                .add(linkTo(LotApiController.class).withRel("lots"))
                .add(linkTo(methodOn(UtilisateurApiController.class).afficher(lot.getDonneur().getUsername(), null))
                        .withRel("donneur"));
    }
}
