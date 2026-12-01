package tn.esprit.marketplace1.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI marketplaceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("MS3 - Marketplace scolaire API")
                .version("1.0.0")
                .description("Achat et vente de livres scolaires d'occasion entre parents (niveau primaire) : "
                        + "catégories, livres, annonces, photos et réservations.")
                .contact(new Contact().name("Équipe projet web - Esprit")));
    }
}
