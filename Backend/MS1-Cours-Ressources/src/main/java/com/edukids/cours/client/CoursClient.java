
package com.edukids.cours.client;

import com.edukids.cours.dto.CoursDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(
        name = "cours-local-test",
        url = "http://localhost:8081"
)
public interface CoursClient {

    @GetMapping("/api/cours")
    List<CoursDTO> findAll();

    @GetMapping("/api/cours/{id}")
    CoursDTO findById(@PathVariable("id") UUID id);
}
