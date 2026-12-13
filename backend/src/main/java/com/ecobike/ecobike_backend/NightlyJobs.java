package com.ecobike.ecobike_backend;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NightlyJobs {

    private static final Logger log = LoggerFactory.getLogger(NightlyJobs.class);
    private static final int IMAGES_PER_NIGHT = 200;
    private static final int AI_REFRESH_PER_NIGHT = 20;

    private final BikeModelRepository models;
    private final BikeImageRepository images;
    private final BikeImageService imageService;
    private final RecentViewRepository recentViews;
    private final BikeEnrichmentRepository enrichments;
    private final BikeEnrichmentService enrichmentService;

    public NightlyJobs(BikeModelRepository models, BikeImageRepository images, BikeImageService imageService,
                       RecentViewRepository recentViews, BikeEnrichmentRepository enrichments,
                       BikeEnrichmentService enrichmentService) {
        this.models = models;
        this.images = images;
        this.imageService = imageService;
        this.recentViews = recentViews;
        this.enrichments = enrichments;
        this.enrichmentService = enrichmentService;
    }

    // Every night at 2:00 AM India time: find images for bike models that don't have one yet
    @Scheduled(cron = "0 0 2 * * *", zone = "Asia/Kolkata")
    public void fillMissingImages() {
        int done = 0;
        for (Object[] row : models.findDistinctBrandModel()) {
            if (done >= IMAGES_PER_NIGHT) break;

            String brand = (String) row[0];
            String model = (String) row[1];
            String key = (brand + "|" + model).toLowerCase();
            if (images.existsById(key)) continue;

            try {
                imageService.forModel(brand, model);
                done++;
                Thread.sleep(1000); // pause between requests to be polite to Wikimedia
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("Image lookup failed for {} {}: {}", brand, model, e.getMessage());
            }
        }
        log.info("Nightly image job finished: looked up {} models", done);
    }

    // Every night at 2:30 AM India time: refresh AI facts for bikes viewed in the last 7 days
    @Scheduled(cron = "0 30 2 * * *", zone = "Asia/Kolkata")
    public void refreshRecentlyViewed() {
        Instant weekAgo = Instant.now().minus(Duration.ofDays(7));
        int done = 0;
        for (Long bikeId : recentViews.findRecentBikeIds(weekAgo)) {
            if (done >= AI_REFRESH_PER_NIGHT) break;

            BikeEnrichment existing = enrichments.findById(bikeId).orElse(null);
            boolean stale = existing == null || existing.getFetchedAt() == null
                    || existing.getFetchedAt().isBefore(weekAgo);
            if (!stale) continue;

            try {
                if (existing != null) enrichments.deleteById(bikeId);
                enrichmentService.get(bikeId);
                done++;
            } catch (Exception e) {
                log.warn("AI refresh failed for bike {}: {}", bikeId, e.getMessage());
            }
        }
        log.info("Nightly AI refresh finished: refreshed {} bikes", done);
    }
}