package fr.glia.technoweb.tp.compte;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.security.Principal;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import lombok.RequiredArgsConstructor;

// profil public d'un utilisateur ; ses favoris et conversations ne sont proposés qu'à lui-même
@RestController
@RequestMapping(value = "/utilisateurs", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class UtilisateurApiController {

    private final UtilisateurRepository utilisateurRepository;

    @GetMapping("/{username}")
    public UtilisateurModel afficher(@PathVariable String username, Principal courant) {
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UtilisateurIntrouvableException(username));
        UtilisateurModel model = new UtilisateurModel(utilisateur);
        model.add(linkTo(methodOn(UtilisateurApiController.class).afficher(username, null)).withSelfRel());
        if (courant != null && courant.getName().equals(username)) {
            model.add(lienRacine("favoris"), lienRacine("conversations"));
        }
        return model;
    }

    private static Link lienRacine(String chemin) {
        return Link.of(ServletUriComponentsBuilder.fromCurrentContextPath().path("/" + chemin).toUriString(), chemin);
    }
}
