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

// API HAL des lots : mêmes URL et mêmes règles métier que LotController, Accept départage
@RestController
@RequestMapping(value = "/lots", produces = { MediaTypes.HAL_JSON_VALUE, MediaType.APPLICATION_JSON_VALUE })
@RequiredArgsConstructor
public class LotApiController {

    private final LotService lotService;
    private final LotModelAssembler assembler;
    private final PagedResourcesAssembler<Lot> pagedAssembler;

    @GetMapping
    public PagedModel<LotModel> lister(@RequestParam(defaultValue = "0") int page) {
        return pagedAssembler.toModel(lotService.lister(page), assembler);
    }

    @GetMapping("/{id}")
    public LotModel afficher(@PathVariable Long id) {
        return assembler.toCompleteModel(lotService.trouver(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LotModel> creer(@Valid @RequestBody FormulaireLot formulaire, Principal utilisateur) {
        Lot lot = lotService.creer(utilisateur.getName(), formulaire.getTitre(), formulaire.getDescription(),
                formulaire.getAnnonceIds());
        LotModel model = assembler.toCompleteModel(lotService.trouver(lot.getId()));
        return ResponseEntity.created(linkTo(methodOn(LotApiController.class).afficher(lot.getId())).toUri())
                .body(model);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LotModel modifier(@PathVariable Long id, @Valid @RequestBody FormulaireLot formulaire,
            Principal utilisateur) {
        lotService.modifier(utilisateur.getName(), id, formulaire.getTitre(), formulaire.getDescription(),
                formulaire.getAnnonceIds());
        return assembler.toCompleteModel(lotService.trouver(id));
    }

    @PutMapping(path = "/{id}/statut", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LotModel changerStatut(@PathVariable Long id, @Valid @RequestBody FormulaireStatut formulaire,
            Principal utilisateur) {
        lotService.changerStatut(utilisateur.getName(), id, formulaire.getStatut());
        return assembler.toCompleteModel(lotService.trouver(id));
    }
}
