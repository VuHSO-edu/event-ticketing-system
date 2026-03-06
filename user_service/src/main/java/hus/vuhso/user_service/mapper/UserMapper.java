package hus.vuhso.user_service.mapper;

import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.entity.User;

public class UserMapper {

    public static UserProfileResponse mapToResponse (User user){
        return UserProfileResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
