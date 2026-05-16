package hus.vuhso.user_service.entity;

import hus.vuhso.user_service.entity.role.RoleUser;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private RoleUser role;

    @Column(name = "createdAt", nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updatedAt", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "isDeleted", nullable = false)
    private String isDeleted;

    @Column(name = "is_verified", nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "otp", length = 10, columnDefinition = "VARCHAR(10) DEFAULT NULL")
    private String otp;

    @Column(name = "otp_expiry", columnDefinition = "TIMESTAMP DEFAULT NULL")
    private LocalDateTime otpExpiry;

    @Column(name = "access_token", length = 5000, nullable = true)
    private String accessToken;

    @Column(name = "refresh_token", length = 5000, nullable = true)
    private String refreshToken;

    @Column(name = "file_id")
    private Long fileId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", insertable = false, updatable = false)
    private ResFile file;
}
