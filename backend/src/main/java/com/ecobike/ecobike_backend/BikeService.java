package com.ecobike.ecobike_backend;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class BikeService {

    private final BikeRepository repo;
    private final BikeEnrichmentRepository enrichments;

    public BikeService(BikeRepository repo, BikeEnrichmentRepository enrichments) {
        this.repo = repo;
        this.enrichments = enrichments;
    }

    public List<String> brands(String region) {
        return repo.findDistinctBrands(normalize(region));
    }

    public List<String> models(String region, String brand) {
        return repo.findDistinctModels(normalize(region), brand);
    }

    public List<BikeDto> variants(String region, String brand, String model) {
        return repo.findByRegionAndBrandAndModelOrderByYearDesc(normalize(region), brand, model)
                .stream()
                .map(this::withWebData)
                .toList();
    }

    public BikeDto byId(Long id) {
        return repo.findById(id)
                .map(this::withWebData)
                .orElseThrow(() -> new BikeNotFoundException(id));
    }

    // Fills empty dataset fields with the saved web lookup, if we have one for this bike
    private BikeDto withWebData(Bike bike) {
        BikeDto dto = BikeDto.from(bike);
        BikeEnrichment e = enrichments.findById(bike.getId()).orElse(null);
        if (e == null) return dto;

        List<String> filled = new ArrayList<>();

        Double mileage = dto.mileageKmpl();
        if (mileage == null && e.getMileageKmpl() != null) { mileage = e.getMileageKmpl(); filled.add("mileageKmpl"); }

        Double power = dto.powerHp();
        if (power == null && e.getPowerHp() != null) { power = e.getPowerHp(); filled.add("powerHp"); }

        Double weight = dto.weightKg();
        if (weight == null && e.getWeightKg() != null) { weight = e.getWeightKg(); filled.add("weightKg"); }

        Double tank = dto.fuelTankL();
        if (tank == null && e.getFuelTankL() != null) { tank = e.getFuelTankL(); filled.add("fuelTankL"); }

        String transmission = dto.transmission();
        if (transmission == null && e.getTransmission() != null) { transmission = e.getTransmission(); filled.add("transmission"); }

        // CO₂ for petrol bikes: about 2310 g of CO₂ per litre burned
        Double co2 = dto.co2GKm();
        String co2Source = dto.co2Source();
        if (co2 == null && mileage != null && mileage > 0 && "Petrol".equalsIgnoreCase(dto.fuelType())) {
            co2 = (double) Math.round(2310 / mileage);
            co2Source = "ESTIMATED";
        }

        return new BikeDto(
                dto.id(), dto.region(), dto.brand(), dto.model(), dto.year(),
                dto.category(), dto.engineCc(), power, mileage,
                dto.fuelType(), transmission, weight, tank,
                dto.price(), dto.currency(), co2, co2Source,
                filled, e.getLive()
        );
    }

        // Full bike details (with web data filled in) for a list of ids
    public List<BikeDto> byIds(List<Long> ids) {
        return repo.findAllById(ids).stream()
                .map(this::withWebData)
                .toList();
    }
    // Accepts "india", "INDIA" or anything else, and defaults to INDIA
    private String normalize(String region) {
        return "GLOBAL".equalsIgnoreCase(region) ? "GLOBAL" : "INDIA";
    }
}