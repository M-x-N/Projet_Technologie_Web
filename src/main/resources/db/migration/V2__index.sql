-- Index des requêtes fréquentes (mesurés avec EXPLAIN ANALYZE sur 200 000 annonces et 500 000 messages).
-- PostgreSQL n'indexe pas automatiquement les clés étrangères.

-- annonces d'un auteur, les plus récentes d'abord (« Mes annonces », profil public)
create index idx_annonce_auteur_date on annonce (auteur_id, date_publication desc);

-- messages d'une conversation dans l'ordre, et comptage des non lus
create index idx_message_conversation_date on message (conversation_id, date_envoi);

-- conversations d'une annonce ou d'un lot (refus de suppression, contrôle d'existence)
create index idx_conversation_annonce on conversation (annonce_id);
create index idx_conversation_lot on conversation (lot_id);

-- favoris à supprimer avec une annonce
create index idx_favori_annonce on favori (annonce_id);

-- liste paginée des lots (tri sur la date de création puis l'identifiant)
create index idx_lot_date_creation on lot (date_creation desc, id desc);
create index idx_lot_donneur on lot (donneur_id);

-- annonces d'un lot (annonce_id est déjà couvert par sa contrainte d'unicité)
create index idx_lot_annonce_lot on lot_annonce (lot_id);
