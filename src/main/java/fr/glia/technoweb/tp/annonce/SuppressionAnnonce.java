package fr.glia.technoweb.tp.annonce;

// publié juste avant la suppression d'une annonce, dans la même transaction :
// les autres modules (favoris, lots, conversations) peuvent nettoyer ou refuser
public record SuppressionAnnonce(Long annonceId) {
}
