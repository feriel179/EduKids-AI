package tn.edukids.api_gateway.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reponse de repli renvoyee par le circuit breaker lorsque MS4 Gamification
 * est indisponible (instance arretee, timeout, trop d'erreurs).
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/ms4")
    public ResponseEntity<Map<String, Object>> ms4Fallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        body.put("error", "Service Unavailable");
        body.put("service", "ms4-gamification");
        body.put("message", "Le service de gamification est temporairement indisponible. Veuillez reessayer plus tard.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
