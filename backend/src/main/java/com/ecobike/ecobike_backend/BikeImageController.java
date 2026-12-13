package com.ecobike.ecobike_backend;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bikes")
public class BikeImageController {

    private final BikeImageService images;

    public BikeImageController(BikeImageService images) {
        this.images = images;
    }

    // GET /api/bikes/{id}/image  (public, like the other bike endpoints)
    @GetMapping("/{id}/image")
    public ResponseEntity<?> image(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(images.forBike(id));
        } catch (BikeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}