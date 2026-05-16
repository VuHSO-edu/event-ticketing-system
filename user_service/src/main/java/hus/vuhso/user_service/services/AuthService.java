package hus.vuhso.user_service.services;

import hus.vuhso.user_service.dto.request.ChangePasswordRequest;
import hus.vuhso.user_service.dto.request.LoginRequest;
import hus.vuhso.user_service.dto.request.RegisterRequest;
import hus.vuhso.user_service.dto.request.VerifyEmailRequest;
import hus.vuhso.user_service.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
    void verifyEmail(VerifyEmailRequest request);
}
