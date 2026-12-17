package fr.glia.technoweb.tp.recherche;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Component
class RechercheModelAssembler implements RepresentationModelAssembler<RechercheSauvegardee, RechercheModel> {

    @Override
    public RechercheModel toModel(RechercheSauvegardee recherche) {
        // le lien "annonces" relance la recherche, comme le bouton Relancer de la page HTML
        String annonces = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString()
                + UrlAnnonces.pour(recherche.criteresRecherche());
        return new RechercheModel(recherche)
                .add(linkTo(methodOn(RechercheApiController.class).afficher(recherche.getId(), null)).withSelfRel())
                .add(linkTo(RechercheApiController.class).withRel("recherches"))
                .add(Link.of(annonces, "annonces"));
    }
}
