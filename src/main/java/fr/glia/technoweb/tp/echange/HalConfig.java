package fr.glia.technoweb.tp.echange;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.mediatype.hal.HalConfiguration;
import org.springframework.http.MediaType;

@Configuration
class HalConfig {

    // remplace le réglage par défaut de Spring Boot : on garde application/json servi en HAL,
    // et un lot à un seul élément garde le même format (tableau) que les autres
    @Bean
    HalConfiguration halConfiguration() {
        return new HalConfiguration()
                .withMediaType(MediaType.APPLICATION_JSON)
                .withRenderSingleLinksFor(IanaLinkRelations.ITEM, HalConfiguration.RenderSingleLinks.AS_ARRAY);
    }
}
