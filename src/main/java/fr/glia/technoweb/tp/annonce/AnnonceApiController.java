package fr.glia.technoweb.tp.annonce;

import org.springframework.data.web.PagedResourcesAssembler;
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
 * Représentation JSON/HAL des annonces, sur les mêmes URL que AnnonceController :
 * Spring choisit le contrôleur selon l'en-tête Accept (négociation de contenu).
 */
@RestController
@RequestMapping(value = "/annonces", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class AnnonceApiController {

    private final AnnonceService annonceService;
    private final AnnonceModelAssembler assembler;
    private final PagedResourcesAssembler<Annonce> pagedAssembler;

    /** Page d'annonces résumées, avec liens de pagination (first, prev, next, last). */
    @GetMapping
    public PagedModel<AnnonceModel> lister(@RequestParam(defaultValue = "0") int page) {
        return pagedAssembler.toModel(annonceService.lister(page), assembler);
    }

    @GetMapping("/{id}")
    public AnnonceModel afficher(@PathVariable Long id) {
        return assembler.toCompleteModel(annonceService.trouver(id));
    }
}
