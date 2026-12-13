package com.ecobike.ecobike_backend;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    public record AnalyzeRequest(Long id) {}

    private final BikeService bikes;
    private final GeminiService gemini;
    private final BikeEnrichmentService enrichment;

    public AiController(BikeService bikes, GeminiService gemini, BikeEnrichmentService enrichment) {
        this.bikes = bikes;
        this.gemini = gemini;
        this.enrichment = enrichment;
    }

    // POST /api/ai/analyze  body: {"id": 26465}
    @PostMapping("/analyze")
    public ResponseEntity<Map<String, String>> analyze(@RequestBody AnalyzeRequest req) {
        if (!gemini.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "GEMINI_API_KEY is not set"));
        }
        try {
            BikeDto bike = bikes.byId(req.id());

            // Web facts are optional: if the lookup fails, analyse using dataset values only
            BikeEnrichmentService.Enrichment facts = null;
            try {
                facts = enrichment.get(req.id());
            } catch (Exception ignored) {
                // facts stays null
            }

            String text = gemini.generate(analysisPrompt(bike, facts));
            return ResponseEntity.ok(Map.of("analysis", text));
        } catch (BikeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "AI request failed: " + e.getMessage()));
        }
    }

    private String analysisPrompt(BikeDto b, BikeEnrichmentService.Enrichment f) {
        String tag = f == null ? "" : (Boolean.FALSE.equals(f.live()) ? "AI estimate" : "live web data");

        Double wPower = f == null ? null : f.powerHp();
        Double wWeight = f == null ? null : f.weightKg();
        Double wFuelTank = f == null ? null : f.fuelTankL();
        Double wMileage = f == null ? null : f.mileageKmpl();
        String wTransmission = f == null ? null : f.transmission();
        String wMaintenance = f == null ? null : f.maintenance();
        String wReliability = f == null ? null : f.reliability();
        String wAlternatives = f == null ? null : f.alternatives();

        return """
                You are an eco-mobility advisor. Analyse this two-wheeler.
                Use the dataset values first. Where a dataset value is "unknown", use the web facts if they have one.
                Values with a source in brackets came from the web. Keep those brackets in your answer.
                Do not invent numbers or facts that are not listed below. If no source has a value, say the data is not available.
                Write plain text only. Do not use markdown symbols such as #, * or -.

                Bike: %s %s (%s, %s)
                Category: %s
                Engine: %s
                Power: %s
                Weight: %s
                Fuel tank: %s
                Fuel type: %s | Transmission: %s
                Mileage: %s
                CO2: %s (source: %s)
                Price: %s %s

                Web notes:
                Maintenance notes: %s
                Reliability notes: %s
                Alternatives notes: %s

                Answer with these headings, each with 1-3 short sentences:
                Eco-friendly verdict
                Why
                Suitable for (who should buy it)
                Daily use
                Fuel economy
                Maintenance (use the maintenance notes; say "not in the data" if unknown)
                Reliability (use the reliability notes; say "not in the data" if unknown)
                Better alternatives from the same brand or category (use the alternatives notes; say "not in the data" if unknown)
                """.formatted(
                b.brand(), b.model(), b.region(), b.year() == null ? "year unknown" : b.year(),
                or(b.category()),
                pick(b.engineCc(), "engineCc", b, null, " cc", tag),
                pick(b.powerHp(), "powerHp", b, wPower, " hp", tag),
                pick(b.weightKg(), "weightKg", b, wWeight, " kg", tag),
                pick(b.fuelTankL(), "fuelTankL", b, wFuelTank, " L", tag),
                or(b.fuelType()), pick(b.transmission(), "transmission", b, wTransmission, "", tag),
                pick(b.mileageKmpl(), "mileageKmpl", b, wMileage, " km/l", tag),
                or(b.co2GKm()), or(b.co2Source()),
                or(b.price()), or(b.currency()),
                note(wMaintenance, tag),
                note(wReliability, tag),
                note(wAlternatives, tag));
    }

    // dataVal is the value after BikeService merged in web data.
    // If the key is listed in webFields, the value came from the web, so tag it.
    private static String pick(Object dataVal, String key, BikeDto b, Object webVal, String unit, String tag) {
        if (dataVal != null) {
            boolean fromWeb = b.webFields() != null && b.webFields().contains(key);
            if (!fromWeb) return dataVal + unit;
            String webTag = Boolean.FALSE.equals(b.webLive()) ? "AI estimate" : "live web data";
            return dataVal + unit + " [" + webTag + "]";
        }
        if (webVal != null) return webVal + unit + " [" + tag + "]";
        return "unknown";
    }

    private static String note(String text, String tag) {
        return text == null ? "unknown" : text + " [" + tag + "]";
    }

    private static String or(Object v) {
        return v == null ? "unknown" : v.toString();
    }
}   