package fr.glia.technoweb.tp.recherche;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

import java.security.Principal;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

// API HAL des notifications : mêmes URL que NotificationController, Accept départage.
// Les notifications sont créées par l'application : ni POST ni DELETE.
@RestController
@RequestMapping(value = "/notifications", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class NotificationApiController {

    private final NotificationService notificationService;
    private final NotificationModelAssembler assembler;

    // seulement les notifications de l'utilisateur connecté, les plus récentes d'abord
    @GetMapping
    public CollectionModel<NotificationModel> lister(Principal utilisateur) {
        return assembler.toCollectionModel(notificationService.lister(utilisateur.getName()))
                .add(linkTo(NotificationApiController.class).withSelfRel());
    }

    @GetMapping("/{id}")
    public NotificationModel afficher(@PathVariable Long id, Principal utilisateur) {
        return assembler.toModel(notificationService.trouverPourDestinataire(utilisateur.getName(), id));
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public NotificationModel modifier(@PathVariable Long id, @Valid @RequestBody MarquageNotification requete,
            Principal utilisateur) {
        return assembler.toModel(notificationService.marquerLue(utilisateur.getName(), id));
    }

    // corps JSON du PATCH : {"lue": true} ; une notification lue ne redevient pas non lue
    public record MarquageNotification(
            @NotNull @AssertTrue(message = "Une notification ne peut que passer à lue") Boolean lue) {
    }
}
