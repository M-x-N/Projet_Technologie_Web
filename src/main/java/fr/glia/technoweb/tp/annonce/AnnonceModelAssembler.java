package fr.glia.technoweb.tp.annonce;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
class AnnonceModelAssembler implements RepresentationModelAssembler<Annonce, AnnonceModel> {

    // version résumée, pour les listes
    @Override
    public AnnonceModel toModel(Annonce annonce) {
        return ajouterLiens(AnnonceModel.resume(annonce), annonce);
    }

    AnnonceModel toCompleteModel(Annonce annonce) {
        return ajouterLiens(AnnonceModel.complet(annonce), annonce);
    }

    private AnnonceModel ajouterLiens(AnnonceModel model, Annonce annonce) {
        return model
                .add(linkTo(methodOn(AnnonceApiController.class).afficher(annonce.getId())).withSelfRel())
                .add(linkTo(AnnonceApiController.class).withRel("annonces"));
    }
}
