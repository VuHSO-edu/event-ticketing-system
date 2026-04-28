package hus.vuhso.user_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String username;
    private String role;
    private String email;
    private String accessToken;
    private String refreshToken;
}