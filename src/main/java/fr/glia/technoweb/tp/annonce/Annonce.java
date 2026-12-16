package fr.glia.technoweb.tp.annonce;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import fr.glia.technoweb.tp.compte.Utilisateur;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime datePublication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Etat etat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAnnonce statut = StatutAnnonce.DISPONIBLE;

    @Embedded
    private ZoneGeo zone;

    @ElementCollection
    @CollectionTable(name = "annonce_mot_cle", joinColumns = @JoinColumn(name = "annonce_id"))
    @Column(name = "mot_cle", nullable = false)
    private Set<String> motsCles = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "annonce_mode_remise", joinColumns = @JoinColumn(name = "annonce_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "mode_remise", nullable = false)
    private Set<ModeRemise> modesRemise = new HashSet<>();

    public Annonce(Utilisateur auteur, String titre, String description, Etat etat, ZoneGeo zone,
            Set<String> motsCles, Set<ModeRemise> modesRemise) {
        this.auteur = auteur;
        this.titre = titre;
        this.description = description;
        this.etat = etat;
        this.zone = zone;
        this.motsCles = new HashSet<>(motsCles);
        this.modesRemise = new HashSet<>(modesRemise);
        this.datePublication = LocalDateTime.now();
    }

    // la date de publication et le statut ne changent pas
    void modifier(String titre, String description, Etat etat, ZoneGeo zone, Set<String> motsCles,
            Set<ModeRemise> modesRemise) {
        this.titre = titre;
        this.description = description;
        this.etat = etat;
        this.zone = zone;
        // on vide puis on remplit les collections au lieu de les remplacer (suivies par JPA)
        this.motsCles.clear();
        this.motsCles.addAll(motsCles);
        this.modesRemise.clear();
        this.modesRemise.addAll(modesRemise);
    }

    void changerStatut(StatutAnnonce nouveau) {
        if (statut == StatutAnnonce.DONNEE) {
            throw new IllegalStateException("L'annonce " + id + " a déjà été donnée");
        }
        statut = nouveau;
    }
}
