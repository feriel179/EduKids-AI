
package com.edukids.cours;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ms1CoursRessourcesApplication {

    public static void main(String[] args) {
        SpringApplication.run(Ms1CoursRessourcesApplication.class, args);
    }

}
