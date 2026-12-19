package fr.glia.technoweb.tp.annonce;

// publié juste après l'enregistrement d'une nouvelle annonce, dans la même transaction :
// les autres modules (recherches sauvegardées) peuvent y réagir sans que l'annonce les connaisse
public record PublicationAnnonce(Long annonceId, String auteur) {
}
