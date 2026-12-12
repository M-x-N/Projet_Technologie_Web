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
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Version;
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

    /** Verrouillage optimiste ; servira aussi de base aux ETag (M10). */
    @Version
    private Long version;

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

    public Annonce(String titre, String description, Etat etat, ZoneGeo zone,
            Set<String> motsCles, Set<ModeRemise> modesRemise) {
        this.titre = titre;
        this.description = description;
        this.etat = etat;
        this.zone = zone;
        this.motsCles = new HashSet<>(motsCles);
        this.modesRemise = new HashSet<>(modesRemise);
        this.datePublication = LocalDateTime.now();
    }
}
