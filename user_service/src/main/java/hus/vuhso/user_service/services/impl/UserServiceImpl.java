package hus.vuhso.user_service.services.impl;

import hus.vuhso.user_service.dto.request.UpdateProfileRequest;
import hus.vuhso.user_service.dto.response.UserProfileResponse;
import hus.vuhso.user_service.mapper.UserMapper;
import hus.vuhso.user_service.repository.UserRepository;
import hus.vuhso.user_service.services.UserService;
import hus.vuhso.user_service.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
// implements UserDetailsService để load user từ db vào Spring Security
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new User(
                user.getUsername(),
                user.getPassword(),
                // Spring Security không hiểu role trong enum như ADMIN,.. nó chỉ hiểu
                // ROLE_ADMIN, ROLE_USER nên phải thêm ROLE_ vào trước role của user
                // Spring security không làm việc với String thuần mà nó làm việc thông qua
                // interface GrantedAuthority (SimpleGrantedAuthority là implementation của nó.)
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    @Override
    public UserProfileResponse getProfile() {
        try {
            String username = SecurityUtils.getCurrentUsername();
            log.info("Current user: {}", username);

            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found" + username));

            return UserMapper.mapToResponse(user);

        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("User not found");
        }
    }

    @Override
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        try {
            String username = SecurityUtils.getCurrentUsername();
            log.info("Current user: {}", username);

            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found" + username));

            if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {

                userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
                    if (u.getId().equals(user.getId())) {
                        throw new RuntimeException("Email already exists");
                    }
                });
                user.setEmail(request.getEmail());
            }

            userRepository.save(user);

            return UserMapper.mapToResponse(user);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("User not found");
        }
    }


    @Override
    public List<UserProfileResponse> getAllUsers() {
        try {
            return userRepository.findAll().stream()
                    .map(UserMapper::mapToResponse)
                    .toList();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error getting users");
        }
    }

    @Override
    public UserProfileResponse getUserById(Long id) {
        try {
            return UserMapper.mapToResponse(userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found")));
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error getting user");
        }
    }

    @Override
    public void deleteUserById(Long id) {
        try {
            var user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setIsDeleted("Y");
            userRepository.save(user);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error deleting user");
        }
    }
}
