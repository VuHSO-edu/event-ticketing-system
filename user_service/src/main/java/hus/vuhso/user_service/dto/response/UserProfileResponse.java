package hus.vuhso.user_service.dto.response;

import hus.vuhso.user_service.entity.role.RoleUser;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserProfileResponse {
    private String username;
    private String email;
    private RoleUser role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
