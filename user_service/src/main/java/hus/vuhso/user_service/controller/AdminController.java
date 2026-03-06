package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.services.UserService;
import hus.vuhso.user_service.util.ApiPaths;
import hus.vuhso.user_service.util.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/get-all-users")
    public BaseResponse<List<UserProfileResponse>> getAllUsers() {
        return BaseResponse.success(userService.getAllUsers());
    }

    @GetMapping("/get-user-by-id")
    public BaseResponse<UserProfileResponse> getUserById(@RequestParam Long id) {
        return BaseResponse.success(userService.getUserById(id));
    }

    @DeleteMapping("/delete-user-by-id")
    public void deleteUserById(@RequestParam Long id) {
        userService.deleteUserById(id);
    }
}
