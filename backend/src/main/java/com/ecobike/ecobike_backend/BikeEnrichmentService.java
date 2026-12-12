package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class BikeEnrichmentService {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?");

    public record Enrichment(Long bikeId, Double powerHp, Double weightKg, Double fuelTankL,
                             Double mileageKmpl, String transmission, String maintenance,
                             String reliability, String alternatives, List<String> sources,
                             Boolean live, String fetchedAt) {}

    private final BikeService bikes;
    private final BikeEnrichmentRepository repo;
    private final GeminiService gemini;
    private final ObjectMapper json = new ObjectMapper();

    public BikeEnrichmentService(BikeService bikes, BikeEnrichmentRepository repo, GeminiService gemini) {
        this.bikes = bikes;
        this.repo = repo;
        this.gemini = gemini;
    }

    // Returns cached facts, or looks them up once and caches them
    public Enrichment get(Long bikeId) {
        BikeEnrichment cached = repo.findById(bikeId).orElse(null);
        if (cached != null) return toDto(cached);

        BikeDto bike = bikes.byId(bikeId);

        boolean live = true;
        GeminiService.GroundedAnswer answer;
        try {
            // First choice: live Google Search results
            answer = gemini.generateWithSearch(prompt(bike, true));
        } catch (RuntimeException e) {
            // Search quota used up or failed: fall back to Gemini's own knowledge
            live = false;
            answer = new GeminiService.GroundedAnswer(gemini.generate(prompt(bike, false)), List.of());
        }

        JsonNode node = parseJson(answer.text());

        BikeEnrichment e = new BikeEnrichment();
        e.setBikeId(bikeId);
        e.setPowerHp(number(node, "power_hp"));
        e.setWeightKg(number(node, "weight_kg"));
        e.setFuelTankL(number(node, "fuel_tank_l"));
        e.setMileageKmpl(number(node, "mileage_kmpl"));
        e.setTransmission(text(node, "transmission"));
        e.setMaintenance(text(node, "maintenance"));
        e.setReliability(text(node, "reliability"));
        e.setAlternatives(text(node, "alternatives"));
        e.setSources(String.join("\n", answer.sourceUrls()));
        e.setLive(live);
        e.setFetchedAt(Instant.now());

        // Save only when something useful was found, so a bad answer is retried next time
        if (hasAnySpec(e)) repo.save(e);

        return toDto(e);
    }

    private static boolean hasAnySpec(BikeEnrichment e) {
        return e.getPowerHp() != null || e.getWeightKg() != null || e.getFuelTankL() != null
                || e.getMileageKmpl() != null || e.getTransmission() != null;
    }

    private String prompt(BikeDto b, boolean live) {
        String how = live
                ? "You are researching a two-wheeler using Google Search. Find reliable, current information for:"
                : "You are an expert on two-wheelers. Web search is not available right now, so use your own knowledge to give your best information for:";
        String rules = live
                ? "Use null for any spec you cannot verify. Do not guess."
                : "Use null for any spec you are not confident about. Do not guess.";
        return """
                %s
                Bike: %s %s (%s market, year %s)
                Known category: %s | Engine: %s cc | Fuel type: %s

                Return ONLY a JSON object, with no markdown and no extra text, using exactly these keys:
                {
                  "power_hp": number or null,
                  "weight_kg": number or null,
                  "fuel_tank_l": number or null,
                  "mileage_kmpl": number or null,
                  "transmission": text or null,
                  "maintenance": "1-3 short sentences: typical service interval and main upkeep",
                  "reliability": "1-3 short sentences on known reliability or common issues, or 'not in the data'",
                  "alternatives": "2-3 similar bikes from the same brand or category, one per line"
                }
                Numbers must be plain numbers without units, for example 62. %s
                """.formatted(
                how,
                b.brand(), b.model(), b.region(), b.year() == null ? "unknown" : b.year(),
                b.category() == null ? "unknown" : b.category(),
                b.engineCc() == null ? "unknown" : b.engineCc(),
                b.fuelType() == null ? "unknown" : b.fuelType(),
                rules);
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

    // Accepts 62, 62.5 and "62 km/l" (Gemini often returns numbers as text)
    private static Double number(JsonNode node, String key) {
        JsonNode n = node.get(key);
        if (n == null || n.isNull()) return null;
        if (n.isNumber()) return n.asDouble();
        Matcher m = NUMBER.matcher(n.asText());
        return m.find() ? Double.parseDouble(m.group()) : null;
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
                e.getMileageKmpl(), e.getTransmission(), e.getMaintenance(), e.getReliability(),
                e.getAlternatives(), sources, e.getLive(),
                e.getFetchedAt() == null ? null : e.getFetchedAt().toString());
    }
}