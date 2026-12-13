package com.ecobike.ecobike_backend;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BikeModelRepository extends JpaRepository<Bike, Long> {

    @Query("select distinct b.brand, b.model from Bike b where b.brand is not null and b.model is not null")
    List<Object[]> findDistinctBrandModel();
}