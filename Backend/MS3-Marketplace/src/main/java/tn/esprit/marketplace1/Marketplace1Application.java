package tn.esprit.marketplace1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class Marketplace1Application {

    public static void main(String[] args) {
        SpringApplication.run(Marketplace1Application.class, args);
    }

}
