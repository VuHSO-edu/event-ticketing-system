package hus.vuhso.user_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
// JwtAuthenticationFilter: Filter này chạy trước mỗi request để kiểm tra JWT
// + Có header Authorization không --> Xem có token không
// + Token có đúng format không --> "Bearer ..."
// + Token có hợp lệ không --> Signature + expiration
// + User có tồn tại không --> Load từ DB
// + Token có đúng với user không --> So sánh thông tin
// + Set authentication --> Để Spring Security biết user đã login
// dùng OncePerRequestFilter: Nó đảm bảo filter chỉ chạy một lần duy nhất cho mỗi request
// Vì sao dùng OncePerRequestFilter:
// Được tích hợp sẵn trong Spring Security, Dễ gắn vào SecurityFilterChain, Có lifecycle đúng với Spring
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;


    // flow method
    // 1. Request đến
    //2. Kiểm tra có Authorization header không
    //3. Nếu không có → bỏ qua
    //4. Nếu có:
    //      - Cắt token
    //      - Decode lấy username
    //      - Load user từ DB
    //      - Validate token
    //      - Tạo Authentication
    //      - Set vào SecurityContext
    //5. Cho request đi tiếp
    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request
            , @NotNull HttpServletResponse response
            , @NotNull FilterChain filterChain) throws ServletException, IOException {

        System.out.println("=== JwtFilter: " + request.getServletPath());
        // Lấy Authorization Header
        final String authHeader = request.getHeader("Authorization");

        // Không có token hoặc không đúng format "Bearer ..."
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        final String username = jwtService.extractUsername(jwt);

        // Chỉ xử lý nếu username hợp lệ và chưa authenticate
        // Vì sao cần check cái này?
        // Spring Security có thể đã authenticate trước đó (ví dụ BasicAuth, session...)
        // Nếu đã có authentication rồi mà ta set lại → có thể ghi đè sai logic.
        // Nên chỉ authenticate khi: Chưa có ai authenticate trước đó
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load user từ DB
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Tạo Authentication Object --> Đây là bước "đăng nhập" trong Spring Security
                // Object này chứa:
                // Principal (userDetails)
                // Credentials (null vì đã login bằng JWT)
                // Authorities (ROLE_USER, ROLE_ADMIN...)
                // Spring Security chỉ hiểu user đã login khi có object này.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                // Dùng để làm gì?
                // Nó thêm:
                //IP address
                //Session ID
                //Vào authentication object.
                //Giúp logging, audit, security tracking.
                //Không bắt buộc nhưng nên có.
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set vào SecurityContext
                // Spring hiểu rằng: User đã authenticated
                // Các annotation như: @PreAuthorize("hasRole('ADMIN')") Mới hoạt động được.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Cho request đi tiếp
        // Nếu không gọi: Request sẽ bị chặn lại tại đây.
        filterChain.doFilter(request, response);
    }
}
