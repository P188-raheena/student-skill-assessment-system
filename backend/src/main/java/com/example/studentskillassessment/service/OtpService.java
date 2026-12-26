
package com.example.studentskillassessment.service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final Map<String, String> otpStorage =
            new ConcurrentHashMap<>();

    private final Set<String> verifiedEmails =
            ConcurrentHashMap.newKeySet();

    private final RestClient restClient = RestClient.create();

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.sender}")
    private String sender;

    private final SecureRandom random = new SecureRandom();

    public String generateOtp(String email) {

        email = email.trim().toLowerCase();

        verifiedEmails.remove(email);

        String otp = String.format(
                "%06d",
                random.nextInt(1000000)
        );

        restClient.post()
                .uri("https://api.brevo.com/v3/smtp/email")
                .header("api-key", apiKey)
                .header("Content-Type", "application/json")
                .body(Map.of(
                        "sender", Map.of("email", sender, "name", "SSAS Team"),
                        "to", List.of(Map.of("email", email)),
                        "subject", "Student Skill Assessment - Email Verification OTP",
                        "textContent", "Hello,\n\nYour verification OTP is: " + otp))
                .retrieve()
                .toBodilessEntity();

        otpStorage.put(email, otp);

        return otp;
    }

    public boolean verifyOtp(String email, String otp) {

        email = email.trim().toLowerCase();

        String storedOtp = otpStorage.get(email);

        if (storedOtp != null && storedOtp.equals(otp)) {

            otpStorage.remove(email);
            verifiedEmails.add(email);

            return true;
        }

        return false;
    }

    public boolean isEmailVerified(String email) {

        return verifiedEmails.contains(
                email.trim().toLowerCase()
        );
    }

    public void removeVerifiedEmail(String email) {

        verifiedEmails.remove(
                email.trim().toLowerCase()
        );
    }
}
