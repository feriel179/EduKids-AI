package tn.esprit.autoloc.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions.circuitBreaker;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@SpringBootApplication
@EnableDiscoveryClient
@LoadBalancerClient(
        name = "EVENEMENTS",
        configuration = EvenementsLoadBalancerConfig.class
)
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {

        // =========================
        // Route Swagger Evenements
        // =========================
        RouterFunction<ServerResponse> swaggerRoute =
                route("EvenementsSwagger")
                        .GET("/api/evenements/v3/api-docs", http())
                        .before(rewritePath(
                                "/api/evenements/(?<segment>.*)",
                                "/${segment}"
                        ))
                        .filter(lb("EVENEMENTS"))
                        .build();

        // =========================
        // Routes Evenements
        // =========================
        RouterFunction<ServerResponse> evenementsRoutes =
                route("Evenements")

                        // GET all
                        .GET("/api/evenements", http())

                        // GET by ID
                        .GET("/api/evenements/**", http())

                        // CREATE
                        .POST("/api/evenements", http())

                        // UPDATE
                        .PUT("/api/evenements/**", http())

                        // DELETE
                        .DELETE("/api/evenements/**", http())

                        // Load Balancer
                        .filter(lb("EVENEMENTS"))

                        // Circuit Breaker
                        .filter(circuitBreaker(config ->
                                config.setId("evenementsCB")
                                        .setFallbackUri(
                                                "forward:/fallback/evenements"
                                        )
                        ))

                        .build();

        return swaggerRoute.and(evenementsRoutes);
    }
}
