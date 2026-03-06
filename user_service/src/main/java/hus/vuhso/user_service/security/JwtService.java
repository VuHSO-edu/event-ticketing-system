package hus.vuhso.user_service.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-token-expiration}")
    private Long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private Long refreshTokenExpiration;

    // generate token

    public String generateAccessToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, accessTokenExpiration);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshTokenExpiration);
    }
    // jwt : header.payload.signature
    // header : type, alg
    // {
    //  "alg": "HS256",   // thuật toán dùng để ký (sign)
    //  "typ": "JWT"      // kiểu token
    //}
    // payload : thông tin về user, thời gian hết hạn, thời gian tạo token,... (claims)
//    {
//        "sub": "1234567890",
//            "name": "John Doe",
//            "admin": true,
//            "iat": 1516239022
//    }
    // signature : Dùng để xác minh token có bị giả mạo không
//     HMACSHA256(
//  base64UrlEncode(header) + "." + base64UrlEncode(payload),
//  secret)
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts.builder()
                // payload
                .claims(extraClaims)
                // sub = username
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                // signature
                .signWith(getSigningKey())
                .compact();
    }

    // validate

    public boolean isTokenValid(String token, UserDetails userDetails) {
        // dùng final để xác định username chỉ được gán 1 giá trị duy nhất
        // , không thể thay đổi sau khi đã gán giá trị ban đầu.
        // Điều này giúp đảm bảo tính bất biến của biến username
        // trong suốt quá trình thực thi của phương thức isTokenValid.
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    // extract

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    private Date extractExpiration(String token) {
        // Vì method extractClaim truyền vào interface Function nên khi viết
        // Claims::getExpiration có thể hiểu là input object Claims output sẽ gọi hàm getExpiration trong Claims
        return extractClaim(token, Claims::getExpiration);
    }
    // Function là một functional interface
    // Function<T, R>: Một hàm nhận vào 1 tham số kiểu T và trả về 1 giá trị kiểu R.
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
