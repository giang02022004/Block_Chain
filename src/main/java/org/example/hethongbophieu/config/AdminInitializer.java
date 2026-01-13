package org.example.hethongbophieu.config;

import org.example.hethongbophieu.entity.User;
import org.example.hethongbophieu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Tự động tạo tài khoản ADMIN khi khởi động ứng dụng
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createDefaultAdmin();
    }

    private void createDefaultAdmin() {
        String adminStudentId = "ADMIN001";
        String adminWallet = "0x0000000000000000000000000000000000000000"; // Dummy wallet

        // Kiểm tra xem admin đã tồn tại chưa
        if (userRepository.existsByStudentId(adminStudentId)) {
            System.out.println("✅ Admin account already exists: " + adminStudentId);
            return;
        }

        try {
            User admin = User.builder()
                    .studentId(adminStudentId)
                    .firstName("Admin")
                    .lastName("System")
                    .fullName("Administrator")
                    .email("admin@hethongbophieu.edu.vn")
                    .phone("0123456789")
                    .passwordHash(passwordEncoder.encode("admin123")) // Mật khẩu mặc định
                    .walletAddress(adminWallet)
                    .signatureVerification("admin_signature")
                    .signedMessage("Admin account - no signature required")
                    .walletVerified(true)
                    .walletConnectedAt(LocalDateTime.now())
                    .role("ADMIN")
                    .isActive(true)
                    .isVerified(true)
                    .department("Quản trị hệ thống")
                    .yearOfStudy(0)
                    .build();

            userRepository.save(admin);

            System.out.println("========================================");
            System.out.println("✅ ADMIN ACCOUNT CREATED SUCCESSFULLY!");
            System.out.println("========================================");
            System.out.println("Username/Student ID: " + adminStudentId);
            System.out.println("Email: admin@hethongbophieu.edu.vn");
            System.out.println("Password: admin123");
            System.out.println("Role: ADMIN");
            System.out.println("========================================");
            System.out.println("⚠️  PLEASE CHANGE THE PASSWORD AFTER FIRST LOGIN!");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("❌ Failed to create admin account: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

