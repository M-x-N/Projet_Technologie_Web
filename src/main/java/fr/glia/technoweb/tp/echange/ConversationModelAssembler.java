package fr.glia.technoweb.tp.echange;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.AnnonceApiController;
import fr.glia.technoweb.tp.compte.UtilisateurApiController;

@Component
class ConversationModelAssembler {

    // version résumée, pour les listes
    ConversationModel resume(Conversation conversation) {
        return ajouterLiens(new ConversationModel(conversation, false), conversation);
    }

    ConversationModel complet(Conversation conversation) {
        return ajouterLiens(new ConversationModel(conversation, true), conversation);
    }

    private ConversationModel ajouterLiens(ConversationModel model, Conversation conversation) {
        model.add(linkTo(methodOn(ConversationApiController.class).afficher(conversation.getId(), null))
                        .withSelfRel())
                .add(linkTo(ConversationApiController.class).withRel("conversations"))
                .add(linkTo(methodOn(UtilisateurApiController.class)
                        .afficher(conversation.getInteresse().getUsername(), null)).withRel("interesse"))
                .add(linkTo(methodOn(UtilisateurApiController.class)
                        .afficher(conversation.getDonneur().getUsername(), null)).withRel("donneur"));
        if (conversation.getAnnonce() != null) {
            model.add(linkTo(methodOn(AnnonceApiController.class).afficher(conversation.getAnnonce().getId()))
                    .withRel("annonce"));
        } else {
            model.add(linkTo(methodOn(LotApiController.class).afficher(conversation.getLot().getId()))
                    .withRel("lot"));
        }
        return model;
    }
}
