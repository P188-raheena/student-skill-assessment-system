
package com.example.studentskillassessment.service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OtpService {

    private final Map<String, String> otpStorage =
            new ConcurrentHashMap<>();

    private final Set<String> verifiedEmails =
            ConcurrentHashMap.newKeySet();

    private final RestClient restClient;
    private final String resendApiKey;
    private final String senderEmail;

    private final SecureRandom random = new SecureRandom();

    public OtpService(
            RestClient.Builder restClientBuilder,
            @Value("${resend.api.key}") String resendApiKey,
            @Value("${resend.from}") String senderEmail) {

        this.restClient = restClientBuilder
                .baseUrl("https://api.resend.com")
                .build();

        this.resendApiKey = resendApiKey;
        this.senderEmail = senderEmail;
    }

    public String generateOtp(String email) {

        email = email.trim().toLowerCase();

        verifiedEmails.remove(email);

        String otp = String.format(
                "%06d",
                random.nextInt(1000000)
        );

        Map<String, Object> request = Map.of(
                "from", senderEmail,
                "to", new String[]{email},
                "subject", "Student Skill Assessment - Email Verification OTP",
                "text", "Hello,\n\nYour verification OTP is:\n\n"
                        + otp
                        + "\n\nRegards,\nStudent Skill Assessment Team"
        );

        restClient.post()
                .uri("/emails")
                .header("Authorization", "Bearer " + resendApiKey)
                .header("Content-Type", "application/json")
                .body(request)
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
