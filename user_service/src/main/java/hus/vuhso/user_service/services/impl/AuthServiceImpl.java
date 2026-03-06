package hus.vuhso.user_service.services.impl;

import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
import hus.vuhso.user_service.dto.response.AuthResponse;
import hus.vuhso.user_service.entity.User;
import hus.vuhso.user_service.entity.role.RoleUser;
import hus.vuhso.user_service.repository.UserRepository;
import hus.vuhso.user_service.security.JwtService;
import hus.vuhso.user_service.services.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request) {
        try {
            var user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setEmail(request.getEmail());
            user.setRole(request.getRole().equals("ORGANIZER") ? RoleUser.ORGANIZER : RoleUser.USER);
            user.setIsDeleted("N");


            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    .build();


            String accessToken = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            user.setAccessToken(accessToken);
            user.setRefreshToken(refreshToken);

            userRepository.save(user);

            return new AuthResponse(
                    user.getUsername(),
                    user.getRole().name(),
                    user.getEmail(),
                    accessToken,
                    refreshToken
            );
        }
        catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Username or email already exists");
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            String accessToken = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            var user = userRepository.findByUsername(request.getUsername()).orElseThrow();
            user.setAccessToken(accessToken);
            user.setRefreshToken(refreshToken);
            userRepository.save(user);

            return new AuthResponse(
                    user.getUsername(),
                    user.getRole().name(),
                    user.getEmail(),
                    accessToken,
                    refreshToken
            );
        }
            catch (Exception e) {
                log.error(e.getMessage());
                throw new RuntimeException("Invalid username or password");
            }
    }
}
