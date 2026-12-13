package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/history")
public class ViewHistoryController {

    private final ViewHistoryRepository history;
    private final AppUserRepository users;
    private final BikeRepository bikes;
    private final BikeService bikeService;

    public ViewHistoryController(ViewHistoryRepository history,
                                 AppUserRepository users,
                                 BikeRepository bikes,
                                 BikeService bikeService) {
        this.history = history;
        this.users = users;
        this.bikes = bikes;
        this.bikeService = bikeService;
    }

    private Optional<Long> currentUserId(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return Optional.empty();
        }
        return users.findByEmail(auth.getName()).map(AppUser::getId);
    }

    // Record that the signed-in user viewed a bike (updates the time if seen before)
    @PostMapping("/{bikeId}")
    public ResponseEntity<?> recordView(@PathVariable Long bikeId, Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
        }
        if (!bikes.existsById(bikeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Bike not found"));
        }

        Long userId = uid.get();
        ViewHistory entry = history.findByUserIdAndBikeId(userId, bikeId).orElseGet(() -> {
            ViewHistory h = new ViewHistory();
            h.setUserId(userId);
            h.setBikeId(bikeId);
            return h;
        });
        entry.setViewedAt(Instant.now());

        try {
            history.save(entry);
        } catch (DataIntegrityViolationException e) {
            // Two requests for the same bike arrived at the same moment. The row
            // already exists, so the view is recorded and there is nothing to fix.
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // The 20 most recently viewed bikes, newest first
    @GetMapping
    public ResponseEntity<?> recent(Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
        }

        List<Long> ids = history.findByUserIdOrderByViewedAtDesc(uid.get()).stream()
                .limit(20)
                .map(ViewHistory::getBikeId)
                .toList();

        // Full bike details with web data filled in
        Map<Long, BikeDto> byId = bikeService.byIds(ids).stream()
                .collect(Collectors.toMap(BikeDto::id, d -> d));

        List<BikeDto> result = ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
        return ResponseEntity.ok(result);
    }
}