package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.services.UserService;
import hus.vuhso.user_service.util.ApiPaths;
import hus.vuhso.user_service.util.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/get-all-users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<List<UserProfileResponse>>> getAllUsers() {
        return ResponseEntity.ok(BaseResponse.success(userService.getAllUsers()));
    }

    @GetMapping("/get-user-by-id")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<UserProfileResponse>> getUserById(@RequestParam Long id) {
        return ResponseEntity.ok(BaseResponse.success(userService.getUserById(id)));
    }

    @DeleteMapping("/delete-user-by-id")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<Void>> deleteUserById(@RequestParam Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok(BaseResponse.success("User deleted successfully", null));
    }
}