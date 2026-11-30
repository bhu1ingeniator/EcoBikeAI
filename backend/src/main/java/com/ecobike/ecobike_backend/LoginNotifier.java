package com.ecobike.ecobike_backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class LoginNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoginNotifier.class);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final JavaMailSender mailSender;
    private final String notifyEmail;

    public LoginNotifier(JavaMailSender mailSender,
                         @Value("${app.notify.email:}") String notifyEmail) {
        this.mailSender = mailSender;
        this.notifyEmail = notifyEmail;
    }

    public void notifyLogin(String userName, String userEmail, String method) {
        if (notifyEmail == null || notifyEmail.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(notifyEmail);
            message.setSubject("EcoBike AI: someone signed in");
            message.setText(
                    "A user signed in to EcoBike AI.\n\n" +
                    "Name: " + userName + "\n" +
                    "Email: " + userEmail + "\n" +
                    "Method: " + method + "\n" +
                    "Time: " + ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).format(FORMAT) + " IST\n"
            );
            mailSender.send(message);
        } catch (Exception e) {
            // Never block a login because the email failed
            log.warn("Login notification could not be sent: {}", e.getMessage());
        }
    }
}