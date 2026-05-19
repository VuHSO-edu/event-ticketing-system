package hus.vuhso.user_service.services.impl;

import hus.vuhso.user_service.dto.request.ChangePasswordRequest;
import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
import hus.vuhso.user_service.dto.request.VerifyEmailRequest;
import hus.vuhso.user_service.dto.response.AuthResponse;
import hus.vuhso.user_service.entity.CustomUserDetails;
import hus.vuhso.user_service.entity.User;
import hus.vuhso.user_service.entity.role.RoleUser;
import hus.vuhso.user_service.repository.UserRepository;
import hus.vuhso.user_service.services.AuthService;
import hus.vuhso.user_service.services.CustomUserDetailsService;
import hus.vuhso.user_service.services.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${app.notification.service-url:http://localhost:8085}")
    private String notificationServiceUrl;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        RoleUser role = RoleUser.USER;
        if (request.getRole() != null) {
            if ("ORGANIZER".equals(request.getRole())) {
                role = RoleUser.ORGANIZER;
            } else if ("ADMIN".equals(request.getRole())) {
                role = RoleUser.ADMIN;
            }
        }

        String otp = String.format("%06d", random.nextInt(999999));
        LocalDateTime otpExpiry = LocalDateTime.now().plusMinutes(10);

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(role)
                .isDeleted("N")
                .isVerified(false)
                .otp(otp)
                .otpExpiry(otpExpiry)
                .build();

        User saved = userRepository.save(user);

        sendOtpEmail(saved.getEmail(), otp);

        log.info("User registered successfully (pending verification): {}", saved.getUsername());

        return AuthResponse.builder()
                .id(saved.getId())
                .username(saved.getUsername())
                .role(saved.getRole().name())
                .email(saved.getEmail())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(request.getUsername());

        if (!passwordEncoder.matches(request.getPassword(), userDetails.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        if (!userDetails.isEnabled()) {
            throw new RuntimeException("User account has been deleted");
        }

        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        if (Boolean.FALSE.equals(user.getIsVerified())) {
            throw new RuntimeException("Email not verified. Please check your email for the verification code.");
        }

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        user.setAccessToken(accessToken);
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        log.info("User logged in successfully: {}", user.getUsername());

        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));

        if (Boolean.TRUE.equals(user.getIsVerified())) {
            throw new RuntimeException("Email is already verified");
        }

        if (user.getOtp() == null || !user.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid verification code");
        }

        if (user.getOtpExpiry() != null && user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification code has expired. Please register again.");
        }

        user.setIsVerified(true);
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);

        log.info("Email verified for user: {}", user.getUsername());
    }

    private void sendOtpEmail(String email, String otp) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = Map.of(
                    "to", email,
                    "subject", "[EventTix] Email Verification Code",
                    "text", "Your verification code is: " + otp + "\n\nThis code expires in 10 minutes.\n\n— EventTix Team"
            );

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(
                    notificationServiceUrl + "/api/notification/send-email",
                    request,
                    String.class
            );

            log.info("OTP email sent to {}", email);
        } catch (Exception e) {
            log.warn("Failed to send OTP email to {}: {}", email, e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid old password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed for user: {}", user.getUsername());
    }
}