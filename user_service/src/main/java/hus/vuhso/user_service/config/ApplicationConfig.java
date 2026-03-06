package hus.vuhso.user_service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {
    private final UserDetailsService userDetailsService;




    // security config
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        // DaoAuthenticationProvider sẽ dùng UserDetailsService để load user từ DB
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // AuthenticationManager là trung tâm xử lý xác thực (authentication) trong Spring Security
        // AuthenticationManager
        //    ↓
        //AuthenticationProvider
        //    ↓
        //UserDetailsService
        //    ↓
        //PasswordEncoder
        // AuthenticationConfiguration là gì? --> Nó là class nội bộ của Spring Security dùng để:
        // Tự động build AuthenticationManager
        // Gắn các AuthenticationProvider bạn đã cấu hình
        // Tích hợp với SecurityFilterChain
        return config.getAuthenticationManager();
        // --> Spring sẽ: Tìm các AuthenticationProvider bạn đã khai báo
        // --> Tạo ProviderManager --> Gắn vào AuthenticationManager
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
