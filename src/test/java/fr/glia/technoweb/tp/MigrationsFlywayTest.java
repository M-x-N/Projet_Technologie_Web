package fr.glia.technoweb.tp;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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
}
