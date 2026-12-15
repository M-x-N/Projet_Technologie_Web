package fr.glia.technoweb.tp.echange;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelProcessor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.AnnonceModel;

// ajoute aux annonces les actions de l'utilisateur connecté, sans toucher au code des annonces
@Component
class LiensAnnonceProcessor implements RepresentationModelProcessor<AnnonceModel> {

    @Override
    public AnnonceModel process(AnnonceModel model) {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification == null || authentification instanceof AnonymousAuthenticationToken
                || !authentification.isAuthenticated()) {
            return model;
        }
        Long id = identifiant(model);
        model.add(linkTo(methodOn(FavoriApiController.class).afficher(id, null)).withRel("favori"));
        // l'auteur n'est connu que sur le détail : les résumés des listes n'ont que le lien favori
        if (model.getAuteur() != null) {
            if (model.getAuteur().equals(authentification.getName())) {
                model.add(linkTo(LotApiController.class).withRel("ajouter-a-un-lot"));
            } else {
                model.add(linkTo(methodOn(ConversationApiController.class)
                        .contacterSurAnnonce(id, null, null)).withRel("contacter"));
            }
        }
        return model;
    }

    // les modèles n'exposent pas leur id : on le lit à la fin de l'URL du lien self
    private static Long identifiant(AnnonceModel model) {
        String href = model.getRequiredLink(IanaLinkRelations.SELF).getHref();
        return Long.valueOf(href.substring(href.lastIndexOf('/') + 1));
    }
}
