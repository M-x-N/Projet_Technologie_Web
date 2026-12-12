package fr.glia.technoweb.tp.annonce;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

/**
 * Construit les représentations HAL d'une annonce et leurs liens. Les URL sont
 * déduites des contrôleurs (linkTo/methodOn) : aucune URL n'est écrite en dur.
 */
@Component
class AnnonceModelAssembler implements RepresentationModelAssembler<Annonce, AnnonceModel> {

    /** Version résumée, utilisée dans les collections. */
    @Override
    public AnnonceModel toModel(Annonce annonce) {
        return ajouterLiens(AnnonceModel.resume(annonce), annonce);
    }

    /** Version complète, pour GET /annonces/{id}. */
    AnnonceModel toCompleteModel(Annonce annonce) {
        return ajouterLiens(AnnonceModel.complet(annonce), annonce);
    }

    private AnnonceModel ajouterLiens(AnnonceModel model, Annonce annonce) {
        return model
                .add(linkTo(methodOn(AnnonceApiController.class).afficher(annonce.getId())).withSelfRel())
                .add(linkTo(AnnonceApiController.class).withRel("annonces"));
    }
}
