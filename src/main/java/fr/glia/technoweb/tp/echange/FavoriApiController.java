package fr.glia.technoweb.tp.echange;

import java.security.Principal;

import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

// API HAL des favoris de l'utilisateur connecté, mêmes règles que FavoriController
@RestController
@RequestMapping(value = "/favoris", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class FavoriApiController {

    private final FavoriService favoriService;
    private final FavoriModelAssembler assembler;
    private final PagedResourcesAssembler<Favori> pagedAssembler;

    @GetMapping
    public PagedModel<FavoriModel> lister(@RequestParam(defaultValue = "0") int page, Principal utilisateur) {
        return pagedAssembler.toModel(favoriService.favoris(utilisateur.getName(), page), assembler);
    }

    @GetMapping("/{annonceId}")
    public FavoriModel afficher(@PathVariable Long annonceId, Principal utilisateur) {
        return assembler.toModel(favoriService.trouver(utilisateur.getName(), annonceId));
    }

    @PutMapping("/{annonceId}")
    public FavoriModel ajouter(@PathVariable Long annonceId, Principal utilisateur) {
        favoriService.ajouter(utilisateur.getName(), annonceId);
        return assembler.toModel(favoriService.trouver(utilisateur.getName(), annonceId));
    }

    @DeleteMapping("/{annonceId}")
    public ResponseEntity<Void> retirer(@PathVariable Long annonceId, Principal utilisateur) {
        favoriService.retirer(utilisateur.getName(), annonceId);
        return ResponseEntity.noContent().build();
    }
}
