package com.ecobike.ecobike_backend;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewHistoryRepository extends JpaRepository<ViewHistory, Long> {

    List<ViewHistory> findByUserIdOrderByViewedAtDesc(Long userId);

    Optional<ViewHistory> findByUserIdAndBikeId(Long userId, Long bikeId);
}