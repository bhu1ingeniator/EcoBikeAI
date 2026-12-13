package com.ecobike.ecobike_backend;

import java.util.List;

public record BikeDto(
        Long id,
        String region,
        String brand,
        String model,
        Integer year,
        String category,
        Double engineCc,
        Double powerHp,
        Double mileageKmpl,
        String fuelType,
        String transmission,
        Double weightKg,
        Double fuelTankL,
        Double price,
        String currency,
        Double co2GKm,
        String co2Source,
        List<String> webFields,   // which fields were filled from the web lookup
        Boolean webLive           // true = live web search, false = AI knowledge, null = unknown
) {
    public static BikeDto from(Bike b) {
        return new BikeDto(
                b.getId(), b.getRegion(), b.getBrand(), b.getModel(), b.getYear(),
                b.getCategory(), b.getEngineCc(), b.getPowerHp(), b.getMileageKmpl(),
                b.getFuelType(), b.getTransmission(), b.getWeightKg(), b.getFuelTankL(),
                b.getPrice(), b.getCurrency(), b.getCo2GKm(), b.getCo2Source(),
                List.of(), null
        );
    }
}