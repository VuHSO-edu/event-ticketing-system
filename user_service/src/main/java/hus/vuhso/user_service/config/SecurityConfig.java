package hus.vuhso.user_service.config;

import hus.vuhso.user_service.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // tắt Cross Site Request Forgery — tấn công giả mạo request.
                // CSRF chỉ cần khi: - Dùng session - Dùng cookie-based auth
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/api/v1/auth/**").permitAll() // login, register
                                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN") // chỉ admin mới được truy cập /api/v1/admin/**
                                .anyRequest().authenticated() // các request khác phải authenticated

                )
                .sessionManagement(
                        session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                        )
                        // Stateless: Không lưu trạng thái user trên server, mỗi request phải có token
                        // Stateful: Lưu trạng thái user trên server, dùng session để quản lý
                        // Vì chúng ta dùng JWT nên chọn Stateless
                )
                .authenticationProvider(
                        // Cách authenticate username/password
                        // Dùng PasswordEncoder gì
                        // So sánh mật khẩu ra sao
                        authenticationProvider
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

}
