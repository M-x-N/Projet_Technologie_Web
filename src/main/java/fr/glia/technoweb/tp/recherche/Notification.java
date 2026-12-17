package fr.glia.technoweb.tp.recherche;

import java.time.LocalDateTime;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// une nouvelle annonce qui correspond à une recherche sauvegardée
@Entity
@Table(name = "notification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    // le propriétaire de la recherche, gardé à part pour lister sans jointure
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Utilisateur destinataire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "annonce_id", nullable = false)
    private Annonce annonce;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recherche_id", nullable = false)
    private RechercheSauvegardee recherche;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false)
    private boolean lue;

    Notification(RechercheSauvegardee recherche, Annonce annonce) {
        this.destinataire = recherche.getProprietaire();
        this.annonce = annonce;
        this.recherche = recherche;
        this.dateCreation = LocalDateTime.now();
    }

    void marquerLue() {
        lue = true;
    }
}
