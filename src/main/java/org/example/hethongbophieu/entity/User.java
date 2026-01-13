package org.example.hethongbophieu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(unique = true, nullable = false, length = 20)
    private String studentId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    private String phone;

    @Column(nullable = false)
    private String passwordHash;

    private String department;

    private Integer yearOfStudy;

    // ===== CÁC FIELD CHO VÍ METAMASK =====

    @Column(unique = true, nullable = false, length = 42)
    private String walletAddress; // Đổi thành NOT NULL - bắt buộc phải có

    @Column(columnDefinition = "TEXT")
    private String signatureVerification; // Lưu chữ ký xác thực ví

    @Column(columnDefinition = "TEXT")
    private String signedMessage; // Message đã ký

    private Boolean walletVerified = false; // Trạng thái verify ví

    private LocalDateTime walletConnectedAt; // Thời gian kết nối ví

    // ===== CÁC FIELD CŨ =====

    @Column(length = 20)
    private String role; // "VOTER" hoặc "ADMIN"

    private Boolean isActive = true;

    private Boolean isVerified = false;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (role == null) role = "VOTER";
        if (walletVerified == null) walletVerified = false;
        if (isActive == null) isActive = true;
        if (isVerified == null) isVerified = false;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
