package hus.vuhso.user_service.mapper;

import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.entity.User;

public class UserMapper {

    public static UserProfileResponse mapToResponse (User user){
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .fileId(user.getFileId())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}