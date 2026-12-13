package fr.glia.technoweb.tp.compte;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Utilisateur inscrire(FormulaireInscription formulaire) {
        String username = formulaire.getUsername().trim();
        // e-mail insensible à la casse
        String email = formulaire.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByUsername(username)) {
            throw new CompteDejaExistantException("username", "Ce pseudo est déjà utilisé");
        }
        if (utilisateurRepository.existsByEmail(email)) {
            throw new CompteDejaExistantException("email", "Cet e-mail est déjà utilisé");
        }
        return utilisateurRepository.save(
                new Utilisateur(username, email, passwordEncoder.encode(formulaire.getMotDePasse())));
    }
}
