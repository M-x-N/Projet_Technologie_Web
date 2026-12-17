package fr.glia.technoweb.tp.echange;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.security.Principal;

import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// API HAL de la messagerie, mêmes règles que ConversationController (participants seuls)
@RestController
@RequestMapping(value = "/conversations", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class ConversationApiController {

    private final ConversationService conversationService;
    private final ConversationModelAssembler assembler;
    private final PagedResourcesAssembler<Conversation> pagedAssembler;

    @GetMapping
    public PagedModel<ConversationModel> lister(@RequestParam(defaultValue = "0") int page, Principal utilisateur) {
        return pagedAssembler.toModel(conversationService.lister(utilisateur.getName(), page), assembler::resume);
    }

    // comme la page web, la consultation marque les messages de l'autre comme lus
    @GetMapping("/{id}")
    public ConversationModel afficher(@PathVariable Long id, Principal utilisateur) {
        return assembler.complet(conversationService.consulter(utilisateur.getName(), id));
    }

    @PostMapping(path = "/{id}/messages", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConversationModel> repondre(@PathVariable Long id,
            @Valid @RequestBody MessageRequete requete, Principal utilisateur) {
        conversationService.envoyer(utilisateur.getName(), id, requete.contenu());
        return cree(conversationService.consulter(utilisateur.getName(), id));
    }

    @PutMapping(path = "/{id}/statut", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ConversationModel changerStatut(@PathVariable Long id, @Valid @RequestBody FormulaireStatut formulaire,
            Principal utilisateur) {
        conversationService.changerStatutDuDon(utilisateur.getName(), id, formulaire.getStatut());
        return assembler.complet(conversationService.consulter(utilisateur.getName(), id));
    }

    @PostMapping(path = "/annonces/{annonceId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConversationModel> contacterSurAnnonce(@PathVariable Long annonceId,
            @Valid @RequestBody MessageRequete requete, Principal utilisateur) {
        Conversation conversation = conversationService.ouvrirSurAnnonce(utilisateur.getName(), annonceId,
                requete.contenu());
        return cree(conversationService.consulter(utilisateur.getName(), conversation.getId()));
    }

    @PostMapping(path = "/lots/{lotId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConversationModel> contacterSurLot(@PathVariable Long lotId,
            @Valid @RequestBody MessageRequete requete, Principal utilisateur) {
        Conversation conversation = conversationService.ouvrirSurLot(utilisateur.getName(), lotId,
                requete.contenu());
        return cree(conversationService.consulter(utilisateur.getName(), conversation.getId()));
    }

    private ResponseEntity<ConversationModel> cree(Conversation conversation) {
        return ResponseEntity
                .created(linkTo(methodOn(ConversationApiController.class).afficher(conversation.getId(), null))
                        .toUri())
                .body(assembler.complet(conversation));
    }
}
