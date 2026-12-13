package com.ecobike.ecobike_backend;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteRepository favorites;
    private final AppUserRepository users;
    private final BikeRepository bikes;
    private final BikeService bikeService;

    public FavoriteController(FavoriteRepository favorites,
                              AppUserRepository users,
                              BikeRepository bikes,
                              BikeService bikeService) {
        this.favorites = favorites;
        this.users = users;
        this.bikes = bikes;
        this.bikeService = bikeService;
    }

    // Returns the logged-in user's id, or empty if not signed in
    private Optional<Long> currentUserId(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return Optional.empty();
        }
        return users.findByEmail(auth.getName()).map(AppUser::getId);
    }

    private ResponseEntity<Map<String, String>> notSignedIn() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please sign in first"));
    }

    // All favourite bikes for the logged-in user (full bike details, with web data filled in)
    @GetMapping
    public ResponseEntity<?> list(Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        List<Long> bikeIds = favorites.findByUserIdOrderByCreatedAtDesc(uid.get())
                .stream().map(Favorite::getBikeId).toList();

        List<BikeDto> result = bikeService.byIds(bikeIds);
        return ResponseEntity.ok(result);
    }

    // Only the bike ids, so the frontend knows which stars to fill
    @GetMapping("/ids")
    public ResponseEntity<?> ids(Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        List<Long> bikeIds = favorites.findByUserIdOrderByCreatedAtDesc(uid.get())
                .stream().map(Favorite::getBikeId).toList();
        return ResponseEntity.ok(bikeIds);
    }

    @PostMapping("/{bikeId}")
    public ResponseEntity<?> add(@PathVariable Long bikeId, Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        if (!bikes.existsById(bikeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Bike not found"));
        }
        if (favorites.findByUserIdAndBikeId(uid.get(), bikeId).isEmpty()) {
            Favorite favorite = new Favorite();
            favorite.setUserId(uid.get());
            favorite.setBikeId(bikeId);
            favorites.save(favorite);
        }
        return ResponseEntity.ok(Map.of("bikeId", bikeId, "favorite", true));
    }

    @DeleteMapping("/{bikeId}")
    public ResponseEntity<?> remove(@PathVariable Long bikeId, Authentication auth) {
        Optional<Long> uid = currentUserId(auth);
        if (uid.isEmpty()) return notSignedIn();

        favorites.findByUserIdAndBikeId(uid.get(), bikeId).ifPresent(favorites::delete);
        return ResponseEntity.ok(Map.of("bikeId", bikeId, "favorite", false));
    }
}