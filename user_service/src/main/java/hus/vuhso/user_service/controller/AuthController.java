package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
import hus.vuhso.user_service.dto.response.AuthResponse;
import hus.vuhso.user_service.services.AuthService;
import hus.vuhso.user_service.util.ApiPaths;
import hus.vuhso.user_service.util.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public BaseResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Register request: {}", request);
        return BaseResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public BaseResponse<AuthResponse> login(@RequestBody LoginRequest request) {
        return BaseResponse.success(authService.login(request));
    }
}
