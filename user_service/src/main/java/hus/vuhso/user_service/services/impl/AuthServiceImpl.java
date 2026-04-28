package hus.vuhso.user_service.services.impl;

import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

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

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(role)
                .isDeleted("N")
                .build();

        User saved = userRepository.save(user);

        CustomUserDetails userDetails = CustomUserDetails.fromUser(saved);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        saved.setAccessToken(accessToken);
        saved.setRefreshToken(refreshToken);
        userRepository.save(saved);

        log.info("User registered successfully: {}", saved.getUsername());

        return AuthResponse.builder()
                .id(saved.getId())
                .username(saved.getUsername())
                .role(saved.getRole().name())
                .email(saved.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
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

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        User user = userRepository.findById(userDetails.getId()).orElseThrow();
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
}