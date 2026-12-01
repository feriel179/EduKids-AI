package tn.esprit.autoloc.gateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class FallbackController {

    @GetMapping("/fallback/evenements")
    public ResponseEntity<Map<String, Object>> evenementFallback() {

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Service Evenements temporairement indisponible",
                        "degraded",
                        true
                )
        );
    }
}