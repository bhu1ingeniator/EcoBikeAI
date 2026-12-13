package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecentViewRepository extends JpaRepository<ViewHistory, Long> {

    @Query("select distinct v.bikeId from ViewHistory v where v.viewedAt >= :since")
    List<Long> findRecentBikeIds(@Param("since") Instant since);
}