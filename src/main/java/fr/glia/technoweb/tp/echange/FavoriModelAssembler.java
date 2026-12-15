package fr.glia.technoweb.tp.echange;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.AnnonceApiController;

@Component
class FavoriModelAssembler implements RepresentationModelAssembler<Favori, FavoriModel> {

    @Override
    public FavoriModel toModel(Favori favori) {
        Long annonceId = favori.getAnnonce().getId();
        return new FavoriModel(favori)
                .add(linkTo(methodOn(FavoriApiController.class).afficher(annonceId, null)).withSelfRel())
                .add(linkTo(FavoriApiController.class).withRel("favoris"))
                .add(linkTo(methodOn(AnnonceApiController.class).afficher(annonceId)).withRel("annonce"));
    }
}
