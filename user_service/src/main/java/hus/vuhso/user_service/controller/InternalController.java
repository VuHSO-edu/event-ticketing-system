package hus.vuhso.user_service.controller;

import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.services.UserService;
import hus.vuhso.user_service.util.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user/v1/internal")
@RequiredArgsConstructor
public class InternalController {

    private final UserService userService;

    @PostMapping("/users/batch")
    public BaseResponse<Map<Long, UserProfileResponse>> getUsersByIds(@RequestBody List<Long> userIds) {
        List<UserProfileResponse> users = userService.getAllUsers().stream()
                .filter(u -> userIds.contains(u.getId()))
                .collect(Collectors.toList());
        Map<Long, UserProfileResponse> result = users.stream()
                .collect(Collectors.toMap(UserProfileResponse::getId, u -> u));
        return BaseResponse.success(result);
    }
}
