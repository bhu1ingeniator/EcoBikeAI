package com.ecobike.ecobike_backend;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

// Web-sourced facts for one bike, looked up once and then cached
@Entity
@Table(name = "bike_enrichment")
@Data
@NoArgsConstructor
public class BikeEnrichment {
    @Id
    private Long bikeId;

    private Double powerHp;
    private Double weightKg;
    private Double fuelTankL;
    private Double mileageKmpl;
    private String transmission;

    @Column(columnDefinition = "TEXT")
    private String maintenance;

    @Column(columnDefinition = "TEXT")
    private String reliability;

    @Column(columnDefinition = "TEXT")
    private String alternatives;

    @Column(columnDefinition = "TEXT")
    private String sources;   // one URL per line

    private Boolean live;     // true = live web search, false = AI knowledge estimate

    private Instant fetchedAt;
}