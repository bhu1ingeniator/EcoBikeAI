package com.ecobike.ecobike_backend;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    public record ChatMessage(String role, String text) {}
    public record ChatRequest(Long bikeId, String message, List<ChatMessage> history) {}

    private final BikeRepository bikes;
    private final ChatService chat;

    public ChatController(BikeRepository bikes, ChatService chat) {
        this.bikes = bikes;
        this.chat = chat;
    }

    @PostMapping
    public ResponseEntity<?> send(@RequestBody ChatRequest req) {
        if (req.bikeId() == null || req.message() == null || req.message().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Pick a bike and type a message"));
        }

        Optional<Bike> bike = bikes.findById(req.bikeId());
        if (bike.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Bike not found"));
        }

        // Keep only the last 10 messages so requests stay small
        List<Map<String, String>> history = (req.history() == null ? List.<ChatMessage>of() : req.history())
                .stream()
                .map(h -> Map.of(
                        "role", h.role() == null ? "user" : h.role(),
                        "text", h.text() == null ? "" : h.text()))
                .toList();
        if (history.size() > 10) {
            history = history.subList(history.size() - 10, history.size());
        }

        try {
            String reply = chat.reply(describe(BikeDto.from(bike.get())), history, req.message().trim());
            return ResponseEntity.ok(Map.of("reply", reply));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "The AI assistant could not answer right now. Please try again."));
        }
    }

    private String describe(BikeDto d) {
        return "Brand: " + n(d.brand()) + "\n"
                + "Model: " + n(d.model()) + "\n"
                + "Year: " + n(d.year()) + "\n"
                + "Mileage: " + n(d.mileageKmpl()) + " km/l\n"
                + "CO2 emission: " + n(d.co2GKm()) + " g/km\n"
                + "Engine: " + n(d.engineCc()) + " cc\n"
                + "Power: " + n(d.powerHp()) + " hp\n"
                + "Weight: " + n(d.weightKg()) + " kg\n"
                + "Fuel tank: " + n(d.fuelTankL()) + " L\n"
                + "Fuel type: " + n(d.fuelType()) + "\n"
                + "Category: " + n(d.category()) + "\n"
                + "Price: " + n(d.price()) + " " + n(d.currency());
    }

    private static String n(Object value) {
        return value == null ? "Not in dataset" : value.toString();
    }
}