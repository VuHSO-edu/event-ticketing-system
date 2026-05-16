package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.request.ChangePasswordRequest;
import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
import hus.vuhso.user_service.dto.request.VerifyEmailRequest;
import hus.vuhso.user_service.dto.response.AuthResponse;
import hus.vuhso.user_service.entity.CustomUserDetails;
import hus.vuhso.user_service.services.AuthService;
import hus.vuhso.user_service.util.ApiPaths;
import hus.vuhso.user_service.util.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Register request: {}", request);
        return BaseResponse.success("Registration successful", authService.register(request));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return BaseResponse.success("Login successful", authService.login(request));
    }

    @PutMapping(value = "/change-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Void> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(userDetails.getId(), request);
        return BaseResponse.success("Password changed successfully", null);
    }

    @PostMapping(value = "/verify-email", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request);
        return BaseResponse.success("Email verified successfully", null);
    }
}
