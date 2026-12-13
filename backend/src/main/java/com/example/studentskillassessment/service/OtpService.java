package com.example.studentskillassessment.service;

import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final Map<String, String> otpStorage =
            new ConcurrentHashMap<>();

    private final Set<String> verifiedEmails =
            ConcurrentHashMap.newKeySet();

    private final JavaMailSender mailSender;

    public OtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public String generateOtp(String email) {

        email = email.trim().toLowerCase();

        verifiedEmails.remove(email);

        String otp = String.format(
                "%06d",
                new Random().nextInt(1000000)
        );

        otpStorage.put(email, otp);

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("studentskillassessment@gmail.com");
        message.setTo(email);
        message.setSubject(
                "Student Skill Assessment - Email Verification OTP"
        );

        message.setText(
                "Hello,\n\nYour verification OTP is:\n\n"
                + otp
                + "\n\nRegards,\nStudent Skill Assessment Team"
        );

        mailSender.send(message);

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