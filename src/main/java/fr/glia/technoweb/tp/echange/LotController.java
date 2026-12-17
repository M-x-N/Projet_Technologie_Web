package fr.glia.technoweb.tp.echange;

import java.security.Principal;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/lots")
@RequiredArgsConstructor
class LotController {

    private final LotService lotService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    String lister(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("lots", lotService.lister(page));
        return "lot/liste";
    }

    @GetMapping(path = "/{id}", produces = MediaType.TEXT_HTML_VALUE)
    String detail(@PathVariable Long id, Model model) {
        model.addAttribute("lot", lotService.trouver(id));
        return "lot/detail";
    }

    @GetMapping("/nouveau")
    String nouveau(Principal utilisateur, Model model) {
        model.addAttribute("formulaireLot", new FormulaireLot());
        return formulaire(model, utilisateur.getName(), null);
    }

    @PostMapping
    String creer(@Valid @ModelAttribute FormulaireLot formulaireLot, BindingResult erreurs,
            Principal utilisateur, Model model) {
        if (!erreurs.hasErrors()) {
            try {
                Lot lot = lotService.creer(utilisateur.getName(), formulaireLot.getTitre(),
                        formulaireLot.getDescription(), formulaireLot.getAnnonceIds());
                return "redirect:/lots/" + lot.getId();
            } catch (LotInvalideException e) {
                erreurs.reject("lot.invalide", e.getMessage());
            }
        }
        return formulaire(model, utilisateur.getName(), null);
    }

    @GetMapping("/{id}/edition")
    String editer(@PathVariable Long id, Principal utilisateur, Model model) {
        Lot lot = lotService.trouver(id);
        if (!lot.getDonneur().getUsername().equals(utilisateur.getName())) {
            throw new AccessDeniedException("Seul le donneur peut modifier son lot");
        }
        model.addAttribute("formulaireLot", FormulaireLot.depuis(lot));
        return formulaire(model, utilisateur.getName(), id);
    }

    @PostMapping("/{id}")
    String modifier(@PathVariable Long id, @Valid @ModelAttribute FormulaireLot formulaireLot,
            BindingResult erreurs, Principal utilisateur, Model model) {
        if (!erreurs.hasErrors()) {
            try {
                lotService.modifier(utilisateur.getName(), id, formulaireLot.getTitre(),
                        formulaireLot.getDescription(), formulaireLot.getAnnonceIds());
                return "redirect:/lots/" + id;
            } catch (LotInvalideException e) {
                erreurs.reject("lot.invalide", e.getMessage());
            }
        }
        return formulaire(model, utilisateur.getName(), id);
    }

    @PostMapping("/{id}/statut")
    String changerStatut(@PathVariable Long id, @Valid @ModelAttribute FormulaireStatut formulaireStatut,
            Principal utilisateur) {
        lotService.changerStatut(utilisateur.getName(), id, formulaireStatut.getStatut());
        return "redirect:/lots/" + id;
    }

    private String formulaire(Model model, String username, Long lotId) {
        model.addAttribute("lotId", lotId);
        model.addAttribute("annoncesProposees", lotService.annoncesProposables(username, lotId));
        return "lot/formulaire";
    }
}
