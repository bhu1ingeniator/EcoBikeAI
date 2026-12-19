package com.ecobike.ecobike_backend;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LoginNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoginNotifier.class);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final RestClient client;
    private final String apiKey;
    private final String notifyEmail;

    public LoginNotifier(@Value("${resend.api.key:}") String apiKey,
                         @Value("${app.notify.email:}") String notifyEmail) {
        this.apiKey = apiKey;
        this.notifyEmail = notifyEmail;
        this.client = RestClient.builder().baseUrl("https://api.resend.com").build();
    }

    public void notifyLogin(String userName, String userEmail, String method) {
        if (apiKey.isBlank() || notifyEmail.isBlank()) {
            return;
        }
        // Skip your own sign-ins: you only want to hear about other users
        if (userEmail != null && userEmail.equalsIgnoreCase(notifyEmail)) {
            return;
        }
        try {
            String text = "A user signed in to EcoBike AI.\n\n"
                    + "Name: " + userName + "\n"
                    + "Email: " + userEmail + "\n"
                    + "Method: " + method + "\n"
                    + "Time: " + ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).format(FORMAT) + " IST\n";

            client.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "from", "EcoBike AI <onboarding@resend.dev>",
                            "to", List.of(notifyEmail),
                            "subject", "EcoBike AI: " + userName + " signed in",
                            "text", text
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // Never block a login because the email failed
            log.warn("Login notification could not be sent: {}", e.getMessage());
        }
    }
}