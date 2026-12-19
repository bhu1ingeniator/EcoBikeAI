package com.ecobike.ecobike_backend;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    public record UserRow(Long id, String name, String email, String pictureUrl,
                          Instant createdAt, Instant lastLoginAt) {}

    private final AppUserRepository users;
    private final String adminEmail;

    public AdminController(AppUserRepository users,
                           @Value("${app.notify.email:}") String adminEmail) {
        this.users = users;
        this.adminEmail = adminEmail;
    }

    // GET /api/admin/users : list of all users, most recent sign-in first (admin only)
    @GetMapping("/users")
    public ResponseEntity<?> users(Authentication auth) {
        if (!isAdmin(auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Admins only"));
        }

        List<UserRow> rows = users.findAll().stream()
                .sorted(Comparator.comparing(AppUser::getLastLoginAt,
                        Comparator.nullsLast(Comparator.<Instant>reverseOrder())))
                .map(u -> new UserRow(u.getId(), u.getName(), u.getEmail(),
                        u.getPictureUrl(), u.getCreatedAt(), u.getLastLoginAt()))
                .toList();

        return ResponseEntity.ok(Map.of("total", rows.size(), "users", rows));
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null
                && auth.isAuthenticated()
                && auth.getName() != null
                && !adminEmail.isBlank()
                && adminEmail.equalsIgnoreCase(auth.getName());
    }
}