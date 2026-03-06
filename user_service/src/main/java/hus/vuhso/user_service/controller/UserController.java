package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.request.UpdateProfileRequest;
import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.services.UserService;
import hus.vuhso.user_service.util.ApiPaths;
import hus.vuhso.user_service.util.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.USERS)
@RequiredArgsConstructor
public class UserController {

    private final UserService  userService;

    @GetMapping("/get-profile")
    public BaseResponse<UserProfileResponse> getProfile() {
        return BaseResponse.success(userService.getProfile());
    }

    @PutMapping("/update-profile")
    public BaseResponse<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return BaseResponse.success(userService.updateProfile(request));
    }




}
