
package com.edukids.cours.controller;

import com.edukids.cours.client.CoursClient;
import com.edukids.cours.dto.CoursDTO;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/feign/cours")
public class CoursFeign {

    private final CoursClient coursClient;

    public CoursFeign(CoursClient coursClient) {
        this.coursClient = coursClient;
    }

    @GetMapping
    public List<CoursDTO> afficherCours() {
        return coursClient.findAll();
    }

    @GetMapping("/{id}")
    public CoursDTO afficherCoursParId(@PathVariable UUID id) {
        return coursClient.findById(id);
    }
}
