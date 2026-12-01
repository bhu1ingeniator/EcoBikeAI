package com.ecobike.ecobike_backend;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(name = "saved_comparisons",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "bike_a_id", "bike_b_id"}))
public class SavedComparison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "bike_a_id", nullable = false)
    private Long bikeAId;

    @Column(name = "bike_b_id", nullable = false)
    private Long bikeBId;

    private Instant createdAt = Instant.now();
}