package hus.vuhso.user_service.services;

import hus.vuhso.user_service.dto.request.UpdateProfileRequest;
import hus.vuhso.user_service.dto.response.UserProfileResponse;

import java.util.List;

public interface UserService {

    UserProfileResponse getProfile(Long userId);

    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);

    List<UserProfileResponse> getAllUsers();

    UserProfileResponse getUserById(Long id);

    void deleteUserById(Long id);
}
