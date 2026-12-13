package com.ecobike.ecobike_backend;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

// One image per brand + model (shared by all variants)
@Entity
@Table(name = "bike_image")
@Data
@NoArgsConstructor
public class BikeImage {
    @Id
    private String modelKey;      // "brand|model", lowercase

    private String brand;
    private String model;
    private String imageUrl;      // null when no image was found

    @Column(columnDefinition = "TEXT")
    private String creditUrl;     // Wikimedia page for the photo

    private Instant fetchedAt;
}