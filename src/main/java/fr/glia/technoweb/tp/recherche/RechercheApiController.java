package fr.glia.technoweb.tp.recherche;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

import java.security.Principal;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

// API HAL des recherches sauvegardées : mêmes URL que RechercheController, Accept départage
@RestController
@RequestMapping(value = "/recherches", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class RechercheApiController {

    private final RechercheService rechercheService;
    private final RechercheModelAssembler assembler;

    // seulement les recherches de l'utilisateur connecté
    @GetMapping
    public CollectionModel<RechercheModel> lister(Principal utilisateur) {
        return assembler.toCollectionModel(rechercheService.lister(utilisateur.getName()))
                .add(linkTo(RechercheApiController.class).withSelfRel());
    }

    @GetMapping("/{id}")
    public RechercheModel afficher(@PathVariable Long id, Principal utilisateur) {
        return assembler.toModel(rechercheService.trouverPourProprietaire(utilisateur.getName(), id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RechercheModel> sauvegarder(@Valid @RequestBody NouvelleRecherche requete,
            Principal utilisateur) {
        CriteresRecherche criteres = requete.criteres() == null ? CriteresRecherche.aucun() : requete.criteres();
        RechercheModel model = assembler.toModel(
                rechercheService.sauvegarder(utilisateur.getName(), requete.nom(), criteres));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    // seule la préférence de notification est modifiable
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public RechercheModel modifier(@PathVariable Long id, @Valid @RequestBody ModificationRecherche requete,
            Principal utilisateur) {
        return assembler.toModel(
                rechercheService.activerNotifications(utilisateur.getName(), id, requete.notificationsActives()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, Principal utilisateur) {
        rechercheService.supprimer(utilisateur.getName(), id);
        return ResponseEntity.noContent().build();
    }

    // corps JSON d'une nouvelle recherche : {"nom": "...", "criteres": {"motCle": "...", ...}}
    public record NouvelleRecherche(
            @NotBlank @Size(max = RechercheSauvegardee.NOM_MAX) String nom,
            CriteresRecherche criteres) {
    }

    // corps JSON du PATCH : {"notificationsActives": false}
    public record ModificationRecherche(@NotNull Boolean notificationsActives) {
    }
}
