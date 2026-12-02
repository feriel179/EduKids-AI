package tn.edukids.api_gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Sans Eureka ni instance MS4 disponible, la route MS4 doit basculer
 * sur le fallback du circuit breaker (503 + message JSON).
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false"
        })
class ApiGatewayApplicationTests {

    @LocalServerPort
    int port;

    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void contextLoads() {
    }

    @Test
    void routeMs4_sansInstance_renvoieFallback503() throws Exception {
        for (String path : new String[] {"/api/badges", "/api/defis/1", "/api/participations", "/api/profils"}) {
            HttpResponse<String> response = get(path);
            assertThat(response.statusCode()).as(path).isEqualTo(503);
            assertThat(response.body()).contains("ms4-gamification");
        }
    }

    @Test
    void routeInconnue_renvoie404() throws Exception {
        assertThat(get("/api/inconnu").statusCode()).isEqualTo(404);
    }
}
