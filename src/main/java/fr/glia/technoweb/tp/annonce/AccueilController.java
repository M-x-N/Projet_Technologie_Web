package fr.glia.technoweb.tp.annonce;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// la page d'accueil du site est la liste des annonces
@Controller
public class AccueilController {

    @GetMapping("/")
    public String accueil() {
        return "redirect:/annonces";
    }
}
