package com.ecobike.ecobike_backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comparisons")
public class SavedComparisonController {

    public record CompareRequest(Long aId, Long bId) {}
    public record SavedComparisonDto(Long id, BikeDto a, BikeDto b) {}

    private final SavedComparisonRepository comparisons;
    private final AppUserRepository users;
    private final BikeRepository bikes;
    private final BikeService bikeService;

    public SavedComparisonController(SavedComparisonRepository comparisons,
                                     AppUserRepository users,
                                     BikeRepository bikes,
                                     BikeService bikeService) {
        this.comparisons = comparisons;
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

    private ResponseEntity<Map<String, String>> notSignedIn() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        List<SavedComparison> rows = comparisons.findByUserIdOrderByCreatedAtDesc(uid.get());

        Set<Long> bikeIds = rows.stream()
                .flatMap(r -> Stream.of(r.getBikeAId(), r.getBikeBId()))
                .collect(Collectors.toSet());

        // Full bike details with web data filled in
        Map<Long, BikeDto> byId = bikeService.byIds(new ArrayList<>(bikeIds)).stream()
                .collect(Collectors.toMap(BikeDto::id, d -> d));

        List<SavedComparisonDto> result = rows.stream()
                .map(r -> new SavedComparisonDto(r.getId(), byId.get(r.getBikeAId()), byId.get(r.getBikeBId())))
                .filter(d -> d.a() != null && d.b() != null)
                .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CompareRequest req, Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        if (req.aId() == null || req.bId() == null || req.aId().equals(req.bId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Pick two different bikes to compare"));
        }
        if (!bikes.existsById(req.aId()) || !bikes.existsById(req.bId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Bike not found"));
        }

        Optional<SavedComparison> existing =
                comparisons.findByUserIdAndBikeAIdAndBikeBId(uid.get(), req.aId(), req.bId());
        if (existing.isPresent()) {
            return ResponseEntity.ok(Map.of("id", existing.get().getId()));
        }

        SavedComparison c = new SavedComparison();
        c.setUserId(uid.get());
        c.setBikeAId(req.aId());
        c.setBikeBId(req.bId());
        SavedComparison saved = comparisons.save(c);
        return ResponseEntity.ok(Map.of("id", saved.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        comparisons.findById(id)
                .filter(c -> c.getUserId().equals(uid.get()))
                .ifPresent(comparisons::delete);
        return ResponseEntity.ok(Map.of("deleted", true));
    }
}