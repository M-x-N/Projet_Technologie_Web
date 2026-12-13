package fr.glia.technoweb.tp.compte;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class ConnexionController {

    @GetMapping("/login")
    String afficher() {
        return "compte/connexion";
    }
}
