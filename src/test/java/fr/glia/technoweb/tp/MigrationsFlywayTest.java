package fr.glia.technoweb.tp;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

// le schéma des migrations doit correspondre exactement aux entités (comme en prod : ddl-auto=validate)
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:migrations;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate" })
class MigrationsFlywayTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private DataSource dataSource;

    @Test
    void lesMigrationsSontAppliqueesEtLeSchemaCorrespondAuxEntites() {
        // le contexte a démarré avec ddl-auto=validate : toute colonne ou table manquante aurait échoué
        assertThat(flyway.info().applied()).isNotEmpty();
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(dataSource).isNotNull();
    }

    // PostgreSQL n'indexe pas les clés étrangères : les parcours paginés et les contrôles d'existence
    // (conversations d'une annonce, favoris à supprimer...) feraient des parcours complets des tables
    @Test
    void lesIndexDesRequetesFrequentesExistent() {
        List<String> index = new JdbcTemplate(dataSource)
                .queryForList("select lower(index_name) from information_schema.indexes", String.class);

        assertThat(index).contains(
                "idx_annonce_auteur_date", "idx_message_conversation_date", "idx_conversation_annonce",
                "idx_conversation_lot", "idx_favori_annonce", "idx_lot_date_creation", "idx_lot_donneur",
                "idx_lot_annonce_lot");
    }
}
