package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class BikeEnrichmentService {

    public record Enrichment(Long bikeId, Double powerHp, Double weightKg, Double fuelTankL,
                             String transmission, String maintenance, String reliability,
                             String alternatives, List<String> sources, String fetchedAt) {}

    private final BikeService bikes;
    private final BikeEnrichmentRepository repo;
    private final GeminiService gemini;
    private final ObjectMapper json = new ObjectMapper();

    public BikeEnrichmentService(BikeService bikes, BikeEnrichmentRepository repo, GeminiService gemini) {
        this.bikes = bikes;
        this.repo = repo;
        this.gemini = gemini;
    }

    // Returns cached facts, or looks them up once on the web and caches them
    public Enrichment get(Long bikeId) {
        BikeEnrichment cached = repo.findById(bikeId).orElse(null);
        if (cached != null) return toDto(cached);

        BikeDto bike = bikes.byId(bikeId);
        GeminiService.GroundedAnswer answer = gemini.generateWithSearch(prompt(bike));
        JsonNode node = parseJson(answer.text());

        BikeEnrichment e = new BikeEnrichment();
        e.setBikeId(bikeId);
        e.setPowerHp(number(node, "power_hp"));
        e.setWeightKg(number(node, "weight_kg"));
        e.setFuelTankL(number(node, "fuel_tank_l"));
        e.setTransmission(text(node, "transmission"));
        e.setMaintenance(text(node, "maintenance"));
        e.setReliability(text(node, "reliability"));
        e.setAlternatives(text(node, "alternatives"));
        e.setSources(String.join("\n", answer.sourceUrls()));
        e.setFetchedAt(Instant.now());
        repo.save(e);

        return toDto(e);
    }

    private String prompt(BikeDto b) {
        return """
                You are researching a two-wheeler using Google Search. Find reliable, current information for:
                Bike: %s %s (%s market, year %s)
                Known category: %s | Engine: %s cc | Fuel type: %s

                Return ONLY a JSON object, with no markdown and no extra text, using exactly these keys:
                {
                  "power_hp": number or null,
                  "weight_kg": number or null,
                  "fuel_tank_l": number or null,
                  "transmission": text or null,
                  "maintenance": "1-3 short sentences: typical service interval and main upkeep",
                  "reliability": "1-3 short sentences on known reliability or common issues, or 'not in the data'",
                  "alternatives": "2-3 similar bikes from the same brand or category, one per line"
                }
                Use null for any spec you cannot verify. Do not guess.
                """.formatted(
                b.brand(), b.model(), b.region(), b.year() == null ? "unknown" : b.year(),
                b.category() == null ? "unknown" : b.category(),
                b.engineCc() == null ? "unknown" : b.engineCc(),
                b.fuelType() == null ? "unknown" : b.fuelType());
    }

    private JsonNode parseJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalStateException("AI answer did not contain any data");
        }
        try {
            return json.readTree(text.substring(start, end + 1));
        } catch (Exception e) {
            throw new IllegalStateException("AI answer could not be read");
        }
    }

    private static Double number(JsonNode node, String key) {
        JsonNode n = node.get(key);
        return n != null && n.isNumber() ? n.asDouble() : null;
    }

    private static String text(JsonNode node, String key) {
        JsonNode n = node.get(key);
        return n != null && !n.isNull() ? n.asText() : null;
    }

    private Enrichment toDto(BikeEnrichment e) {
        List<String> sources = e.getSources() == null || e.getSources().isBlank()
                ? List.of()
                : Arrays.stream(e.getSources().split("\n")).filter(s -> !s.isBlank()).toList();
        return new Enrichment(
                e.getBikeId(), e.getPowerHp(), e.getWeightKg(), e.getFuelTankL(),
                e.getTransmission(), e.getMaintenance(), e.getReliability(), e.getAlternatives(),
                sources, e.getFetchedAt() == null ? null : e.getFetchedAt().toString());
    }
}