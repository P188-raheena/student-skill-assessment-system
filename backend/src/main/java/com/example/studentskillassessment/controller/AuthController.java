package com.example.studentskillassessment.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.studentskillassessment.dto.RegisterDTO;
import com.example.studentskillassessment.entity.Student;
import com.example.studentskillassessment.repository.StudentRepository;
import com.example.studentskillassessment.service.OtpService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class AuthController {

    @Autowired
    private OtpService otpService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    // SEND OTP
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Email is required");
        }

        otpService.generateOtp(email.trim().toLowerCase());

        return ResponseEntity.ok("OTP sent successfully");
    }

    // VERIFY OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");
        String otp = request.get("otp");

        if (email == null || otp == null) {
            return ResponseEntity.badRequest()
                    .body("Email and OTP are required");
        }

        boolean verified = otpService.verifyOtp(email, otp);

        if (verified) {
            return ResponseEntity.ok(
                    "Email verified successfully");
        }

        return ResponseEntity.badRequest()
                .body("Invalid OTP");
    }

    // REGISTER STUDENT
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterDTO dto) {

        String email = dto.getEmail().trim().toLowerCase();

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return ResponseEntity.badRequest()
                    .body("Passwords do not match");
        }

        if (!otpService.isEmailVerified(email)) {
            return ResponseEntity.badRequest()
                    .body("Please verify your email first");
        }

        if (studentRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest()
                    .body("Email already registered");
        }

        Student student = new Student();

        student.setName(dto.getName());
        student.setEmail(email);
        student.setPhone(dto.getPhone());
        student.setPassword(
                passwordEncoder.encode(dto.getPassword()));
        student.setRole("STUDENT");

        Student savedStudent = studentRepository.save(student);

        otpService.removeVerifiedEmail(email);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Account created successfully");
        result.put("id", savedStudent.getId());
        result.put("name", savedStudent.getName());
        result.put("email", savedStudent.getEmail());

        return ResponseEntity.ok(result);
    }

    // STUDENT LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String email = request.get("email");
        String password = request.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                    .body("Email and password are required");
        }

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email.trim().toLowerCase(),
                                    password
                            )
                    );

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            HttpSessionSecurityContextRepository repository =
                    new HttpSessionSecurityContextRepository();

            repository.saveContext(
                    context,
                    httpRequest,
                    httpResponse
            );

            Map<String, Object> result = new HashMap<>();
            result.put("message", "Login successful");
            result.put("email", email);
            result.put("role", authentication.getAuthorities());

            return ResponseEntity.ok(result);

        } catch (Exception e) {

            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }
    }
}