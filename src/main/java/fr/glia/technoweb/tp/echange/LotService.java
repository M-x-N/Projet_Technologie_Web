package fr.glia.technoweb.tp.echange;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.AnnonceService;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

// lecture ouverte à tous ; création et modification réservées au donneur du lot
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LotService {

    static final int TAILLE_PAGE = 20;

    private final LotRepository lotRepository;
    private final AnnonceRepository annonceRepository;
    private final AnnonceService annonceService;
    private final UtilisateurRepository utilisateurRepository;

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Lot creer(String username, String titre, String description, Set<Long> annonceIds) {
        Utilisateur donneur = utilisateurRepository.findByUsername(username).orElseThrow();
        if (lotRepository.existsByAnnoncesIdIn(annonceIds)) {
            throw new LotInvalideException("Une annonce appartient déjà à un lot");
        }
        return lotRepository.save(new Lot(titre, description, donneur, annoncesDuDonneur(username, annonceIds)));
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Lot modifier(String username, Long lotId, String titre, String description, Set<Long> annonceIds) {
        Lot lot = trouver(lotId);
        if (!lot.getDonneur().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul le donneur peut modifier son lot");
        }
        if (lotRepository.existsByAnnoncesIdInAndIdNot(annonceIds, lotId)) {
            throw new LotInvalideException("Une annonce appartient déjà à un autre lot");
        }
        lot.modifier(titre, description, annoncesDuDonneur(username, annonceIds));
        return lot;
    }

    // le statut du lot est dérivé : on met à jour ses annonces, via le service des annonces
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Lot changerStatut(String username, Long lotId, StatutAnnonce statut) {
        Lot lot = trouver(lotId);
        if (!lot.getDonneur().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul le donneur peut changer le statut de son lot");
        }
        boolean uneAnnonceDejaDonnee = lot.getAnnonces().stream()
                .anyMatch(a -> a.getStatut() == StatutAnnonce.DONNEE);
        // un don est définitif : seul « Donné » reste applicable, aux annonces pas encore données
        if (uneAnnonceDejaDonnee && statut != StatutAnnonce.DONNEE) {
            throw new StatutLotNonModifiableException("Une annonce de ce lot a déjà été donnée");
        }
        lot.getAnnonces().stream()
                .filter(a -> a.getStatut() != StatutAnnonce.DONNEE)
                .forEach(a -> annonceService.changerStatut(username, a.getId(), statut));
        return lot;
    }

    public Lot trouver(Long id) {
        return lotRepository.findDetailById(id).orElseThrow(() -> new LotIntrouvableException(id));
    }

    public Page<Lot> lister(int page) {
        return lotRepository.findAllBy(PageRequest.of(Math.max(page, 0), TAILLE_PAGE,
                Sort.by(Sort.Direction.DESC, "dateCreation", "id")));
    }

    public List<Lot> lister() {
        return lotRepository.findAllByOrderByDateCreationDescIdDesc();
    }

    @PreAuthorize("authentication.name == #username")
    public List<Annonce> annoncesProposables(String username, Long lotId) {
        return lotRepository.annoncesProposables(username, lotId == null ? 0L : lotId);
    }

    private Set<Annonce> annoncesDuDonneur(String username, Set<Long> annonceIds) {
        if (annonceIds.isEmpty()) {
            throw new LotInvalideException("Un lot contient au moins une annonce");
        }
        List<Annonce> annonces = annonceRepository.findAllById(annonceIds);
        if (annonces.size() != annonceIds.size()) {
            throw new LotInvalideException("Une annonce du lot est introuvable");
        }
        if (annonces.stream().anyMatch(a -> !a.getAuteur().getUsername().equals(username))) {
            throw new LotInvalideException("Un lot ne regroupe que des annonces de son donneur");
        }
        return new HashSet<>(annonces);
    }
}
