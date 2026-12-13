package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BikeImageService {

    public record Image(String imageUrl, String creditUrl) {}

    private final BikeService bikes;
    private final BikeImageRepository repo;
    private final RestClient client;

    public BikeImageService(BikeService bikes, BikeImageRepository repo) {
        this.bikes = bikes;
        this.repo = repo;
        this.client = RestClient.builder()
                .baseUrl("https://commons.wikimedia.org")
                .defaultHeader("User-Agent", "EcoBikeAI/1.0 (student project)")
                .build();
    }

    public Image forBike(Long bikeId) {
        BikeDto b = bikes.byId(bikeId);
        return forModel(b.brand(), b.model());
    }

    // Looks up the image once per brand + model, then reuses it
    public Image forModel(String brand, String model) {
        String key = (brand + "|" + model).toLowerCase();
        BikeImage cached = repo.findById(key).orElse(null);
        if (cached != null) return toImage(cached);

        Image found;
        try {
            found = search(brand, model);
        } catch (Exception e) {
            // Network or Wikimedia problem: don't save, so it can be retried later
            return new Image(null, null);
        }

        BikeImage row = new BikeImage();
        row.setModelKey(key);
        row.setBrand(brand);
        row.setModel(model);
        row.setFetchedAt(Instant.now());
        if (found != null) {
            row.setImageUrl(found.imageUrl());
            row.setCreditUrl(found.creditUrl());
        }
        repo.save(row);
        return toImage(row);
    }

    @SuppressWarnings("unchecked")
    private Image search(String brand, String model) {
        Map<String, Object> resp = client.get()
                .uri(u -> u.path("/w/api.php")
                        .queryParam("action", "query")
                        .queryParam("generator", "search")
                        .queryParam("gsrsearch", brand + " " + model)
                        .queryParam("gsrnamespace", 6)
                        .queryParam("gsrlimit", 10)
                        .queryParam("prop", "imageinfo")
                        .queryParam("iiprop", "url")
                        .queryParam("iiurlwidth", 640)
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .body(Map.class);

        if (resp == null || resp.get("query") == null) return null;
        Map<String, Object> query = (Map<String, Object>) resp.get("query");
        if (query.get("pages") == null) return null;

        Map<String, Map<String, Object>> pages = (Map<String, Map<String, Object>>) query.get("pages");
        List<Map<String, Object>> list = new ArrayList<>(pages.values());
        list.sort(Comparator.comparingInt(p -> ((Number) p.getOrDefault("index", 999)).intValue()));

        String b = brand.toLowerCase();
        String m = model.toLowerCase();
        for (Map<String, Object> p : list) {
            String title = String.valueOf(p.get("title")).toLowerCase();
            if (!title.contains(b) || !title.contains(m)) continue;
            if (!(title.endsWith(".jpg") || title.endsWith(".jpeg")
                    || title.endsWith(".png") || title.endsWith(".webp"))) continue;

            List<Map<String, Object>> info = (List<Map<String, Object>>) p.get("imageinfo");
            if (info == null || info.isEmpty()) continue;

            return new Image(
                    String.valueOf(info.get(0).get("thumburl")),
                    String.valueOf(info.get(0).get("descriptionurl")));
        }
        return null;
    }

    private Image toImage(BikeImage row) {
        return new Image(row.getImageUrl(), row.getCreditUrl());
    }
}