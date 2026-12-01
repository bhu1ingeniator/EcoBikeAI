package com.ecobike.ecobike_backend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final AppUserRepository users;
    private final FavoriteRepository favorites;
    private final SavedComparisonRepository comparisons;
    private final ViewHistoryRepository history;

    public ProfileController(AppUserRepository users,
                             FavoriteRepository favorites,
                             SavedComparisonRepository comparisons,
                             ViewHistoryRepository history) {
        this.users = users;
        this.favorites = favorites;
        this.comparisons = comparisons;
        this.history = history;
    }

    @GetMapping
    public ResponseEntity<?> profile(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
        }
        Optional<AppUser> found = users.findByEmail(auth.getName());
        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
        }

        AppUser u = found.get();
        Long uid = u.getId();

        List<String> methods = new ArrayList<>();
        if (u.getPasswordHash() != null) methods.add("Email and password");
        if (u.getGoogleId() != null) methods.add("Google");

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("name", u.getName());
        out.put("email", u.getEmail());
        out.put("memberSince", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
        out.put("signInMethods", methods);
        out.put("favouritesCount", favorites.findByUserIdOrderByCreatedAtDesc(uid).size());
        out.put("comparisonsCount", comparisons.findByUserIdOrderByCreatedAtDesc(uid).size());
        out.put("viewedCount", history.findByUserIdOrderByViewedAtDesc(uid).size());
        return ResponseEntity.ok(out);
    }
}