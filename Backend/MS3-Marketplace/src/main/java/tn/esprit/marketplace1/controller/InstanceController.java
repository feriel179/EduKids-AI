package tn.esprit.marketplace1.controller;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class InstanceController {
 @Value("${server.port}") private String port;
 @GetMapping("/api/marketplace/instance")
 public Map<String,String> instance() { return Map.of("service", "MARKETPLACE1", "port", port, "instanceId", "MARKETPLACE1:" + port); }
}
