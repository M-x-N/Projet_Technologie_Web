package fr.glia.technoweb.tp.echange;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceIntrouvableException;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.AnnonceService;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import fr.glia.technoweb.tp.compte.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

// seuls l'intéressé et le donneur accèdent à une conversation
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConversationService {

    static final int TAILLE_PAGE = 20;

    private final ConversationRepository conversationRepository;
    private final AnnonceRepository annonceRepository;
    private final LotRepository lotRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceService annonceService;
    private final LotService lotService;

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Conversation ouvrirSurAnnonce(String username, Long annonceId, String contenu) {
        exigerContenu(contenu);
        Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(() -> new AnnonceIntrouvableException(annonceId));
        exigerAutreQueLeDonneur(username, annonce.getAuteur());
        Utilisateur interesse = utilisateurRepository.findByUsername(username).orElseThrow();
        Conversation conversation = conversationRepository
                .findByInteresseIdAndAnnonceId(interesse.getId(), annonceId)
                .orElseGet(() -> Conversation.surAnnonce(interesse, annonce));
        conversation.ajouterMessage(interesse, contenu.strip());
        return conversationRepository.save(conversation);
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Conversation ouvrirSurLot(String username, Long lotId, String contenu) {
        exigerContenu(contenu);
        Lot lot = lotRepository.findById(lotId).orElseThrow(() -> new LotIntrouvableException(lotId));
        exigerAutreQueLeDonneur(username, lot.getDonneur());
        Utilisateur interesse = utilisateurRepository.findByUsername(username).orElseThrow();
        Conversation conversation = conversationRepository
                .findByInteresseIdAndLotId(interesse.getId(), lotId)
                .orElseGet(() -> Conversation.surLot(interesse, lot));
        conversation.ajouterMessage(interesse, contenu.strip());
        return conversationRepository.save(conversation);
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Message envoyer(String username, Long conversationId, String contenu) {
        exigerContenu(contenu);
        Conversation conversation = trouverPourParticipant(username, conversationId);
        Utilisateur expediteur = utilisateurRepository.findByUsername(username).orElseThrow();
        Message message = conversation.ajouterMessage(expediteur, contenu.strip());
        conversationRepository.flush();
        return message;
    }

    // ouvrir la conversation marque comme lus les messages de l'autre personne
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Conversation consulter(String username, Long conversationId) {
        Conversation conversation = trouverPourParticipant(username, conversationId);
        conversation.marquerLusPour(username);
        return conversation;
    }

    // le donneur seul marque le don réservé ou conclu, via les services de l'annonce ou du lot
    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Conversation changerStatutDuDon(String username, Long conversationId, StatutAnnonce statut) {
        Conversation conversation = trouverPourParticipant(username, conversationId);
        if (!conversation.getDonneur().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul le donneur peut changer le statut du don");
        }
        if (conversation.getAnnonce() != null) {
            annonceService.changerStatut(username, conversation.getAnnonce().getId(), statut);
        } else {
            lotService.changerStatut(username, conversation.getLot().getId(), statut);
        }
        return conversation;
    }

    @PreAuthorize("authentication.name == #username")
    public List<Conversation> lister(String username) {
        return conversationRepository.findDeParticipant(username);
    }

    @PreAuthorize("authentication.name == #username")
    public Page<Conversation> lister(String username, int page) {
        return conversationRepository.findPageDeParticipant(username,
                PageRequest.of(Math.max(page, 0), TAILLE_PAGE));
    }

    // page web : charge aussi les messages (nombre de non lus) en une requête, sans casser la pagination en base
    @PreAuthorize("authentication.name == #username")
    public Page<Conversation> listerAvecMessages(String username, int page) {
        Page<Conversation> conversations = lister(username, page);
        if (!conversations.isEmpty()) {
            // mêmes instances gérées : leurs collections de messages sont initialisées par cette requête
            conversationRepository.chargerMessages(conversations.getContent());
        }
        return conversations;
    }

    @PreAuthorize("authentication.name == #username")
    public long nonLus(String username) {
        return conversationRepository.compterNonLus(username);
    }

    private Conversation trouverPourParticipant(String username, Long conversationId) {
        Conversation conversation = conversationRepository.findDetailById(conversationId)
                .orElseThrow(() -> new ConversationIntrouvableException(conversationId));
        if (!conversation.participe(username)) {
            throw new AccessDeniedException("Conversation réservée à ses participants");
        }
        return conversation;
    }

    private static void exigerContenu(String contenu) {
        if (contenu == null || contenu.isBlank()) {
            throw new ConversationInvalideException("Le message ne peut pas être vide");
        }
    }

    private static void exigerAutreQueLeDonneur(String username, Utilisateur donneur) {
        if (donneur.getUsername().equals(username)) {
            throw new ConversationInvalideException("Vous ne pouvez pas écrire à propos de votre propre don");
        }
    }
}
