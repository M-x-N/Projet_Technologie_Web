package fr.glia.technoweb.tp.annonce;

import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * API HAL des annonces. Mêmes URL que AnnonceController, Spring choisit
 * en fonction de l'en-tête Accept.
 */
@RestController
@RequestMapping(value = "/annonces", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class AnnonceApiController {

    private final AnnonceService annonceService;
    private final AnnonceModelAssembler assembler;
    private final PagedResourcesAssembler<Annonce> pagedAssembler;

    // critères facultatifs, liés depuis les paramètres de la requête (?ville=...&etat=...)
    @GetMapping
    public PagedModel<AnnonceModel> lister(@RequestParam(defaultValue = "0") int page, CriteresRecherche criteres) {
        // les liens de pagination partent de l'URL courante pour garder les critères
        Link base = Link.of(UrlRecherche.courante().toUriString());
        return pagedAssembler.toModel(annonceService.rechercher(criteres, page), assembler, base);
    }

    @GetMapping("/{id}")
    public AnnonceModel afficher(@PathVariable Long id) {
        return assembler.toCompleteModel(annonceService.trouver(id));
    }
}
