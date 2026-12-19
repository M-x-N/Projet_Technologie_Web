package fr.glia.technoweb.tp.recherche;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.AnnonceApiController;

@Component
class NotificationModelAssembler implements RepresentationModelAssembler<Notification, NotificationModel> {

    @Override
    public NotificationModel toModel(Notification notification) {
        return new NotificationModel(notification)
                .add(linkTo(methodOn(NotificationApiController.class).afficher(notification.getId(), null))
                        .withSelfRel())
                .add(linkTo(NotificationApiController.class).withRel("notifications"))
                .add(linkTo(methodOn(AnnonceApiController.class).afficher(notification.getAnnonce().getId()))
                        .withRel("annonce"))
                .add(linkTo(methodOn(RechercheApiController.class).afficher(notification.getRecherche().getId(), null))
                        .withRel("recherche"));
    }
}
