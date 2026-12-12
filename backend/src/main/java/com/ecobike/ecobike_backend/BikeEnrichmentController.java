package com.ecobike.ecobike_backend;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class BikeEnrichmentController {

    private final BikeEnrichmentService service;

    public BikeEnrichmentController(BikeEnrichmentService service) {
        this.service = service;
    }

    // POST /api/ai/bikes/{id}/enrich  (signed-in users only, because it calls Gemini)
    @PostMapping("/bikes/{id}/enrich")
    public ResponseEntity<?> enrich(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.get(id));
        } catch (BikeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Web lookup failed: " + e.getMessage()));
        }
    }
}