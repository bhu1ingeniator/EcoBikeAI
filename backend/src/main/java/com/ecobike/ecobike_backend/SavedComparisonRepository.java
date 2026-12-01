package com.ecobike.ecobike_backend;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedComparisonRepository extends JpaRepository<SavedComparison, Long> {

    List<SavedComparison> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<SavedComparison> findByUserIdAndBikeAIdAndBikeBId(Long userId, Long bikeAId, Long bikeBId);
}