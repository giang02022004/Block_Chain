package org.example.hethongbophieu.service;

import org.example.hethongbophieu.entity.User;
import org.example.hethongbophieu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ===== THÊM IMPORTS CHO WEB3J =====
import org.web3j.crypto.ECDSASignature;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

@Service
public class UserService implements UserDetailsService {  // THÊM implements UserDetailsService

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ========== SPRING SECURITY USER DETAILS ==========
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrStudentId(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("User không tồn tại: " + username));

        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("Tài khoản đã bị vô hiệu hóa");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getStudentId())
                .password(user.getPasswordHash())
                .authorities(Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole())
                ))
                .disabled(!user.getIsActive())
                .build();
    }

    // ========== ĐĂNG KÝ USER ==========
    @Transactional
    public User registerUser(String firstName, String lastName, String studentId,
                             String email, String phone, String password,
                             String walletAddress, String signature, String signedMessage)
            throws Exception {

        // Validate email
        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email đã được đăng ký!");
        }

        // Validate studentId
        if (userRepository.existsByStudentId(studentId)) {
            throw new Exception("Mã sinh viên đã được đăng ký!");
        }

        // Validate wallet
        String walletLowerCase = walletAddress.toLowerCase();
        if (userRepository.existsByWalletAddress(walletLowerCase)) {
            throw new Exception("Ví MetaMask này đã được đăng ký!");
        }

        // Verify signature
        if (!verifyWalletSignature(walletAddress, signedMessage, signature)) {
            throw new Exception("Xác thực chữ ký ví không hợp lệ!");
        }

        // Create user
        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .fullName(firstName + " " + lastName)
                .studentId(studentId)
                .email(email)
                .phone(phone)
                .passwordHash(passwordEncoder.encode(password))
                .walletAddress(walletLowerCase)
                .signatureVerification(signature)
                .signedMessage(signedMessage)
                .walletVerified(true)
                .walletConnectedAt(LocalDateTime.now())
                .role("VOTER")
                .isActive(true)
                .isVerified(false)
                .build();

        return userRepository.save(user);
    }

    // ========== VERIFY METAMASK SIGNATURE ==========
    public boolean verifyWalletSignature(String walletAddress, String message, String signature) {
        try {
            System.out.println("========== VERIFY SIGNATURE DEBUG ==========");
            System.out.println("Wallet Address: " + walletAddress);
            System.out.println("Message: " + message);
            System.out.println("Signature: " + signature);
            System.out.println("Signature length: " + signature.length());

            // Validate inputs
            if (walletAddress == null || walletAddress.isEmpty()) {
                System.out.println("ERROR: Wallet address is null or empty");
                return false;
            }

            if (message == null || message.isEmpty()) {
                System.out.println("ERROR: Message is null or empty");
                return false;
            }

            if (signature == null || signature.isEmpty()) {
                System.out.println("ERROR: Signature is null or empty");
                return false;
            }

            // Parse signature - MetaMask trả về 65 bytes (r + s + v)
            byte[] signatureBytes = Numeric.hexStringToByteArray(signature);

            if (signatureBytes.length != 65) {
                System.out.println("ERROR: Invalid signature length: " + signatureBytes.length + " (expected 65)");
                return false;
            }

            // Tách r, s, v từ signature
            byte[] r = Arrays.copyOfRange(signatureBytes, 0, 32);
            byte[] s = Arrays.copyOfRange(signatureBytes, 32, 64);
            byte v = signatureBytes[64];

            System.out.println("V (raw): " + v);

            // Normalize v - MetaMask trả về 27/28 hoặc 0/1
            if (v < 27) {
                v += 27;
            }

            System.out.println("V (normalized): " + v);

            // Thử nhiều cách format message để tăng khả năng thành công
            String[] messageVariants = {
                message,  // Original
                message.trim(),  // Trimmed
                message.replace("\r\n", "\n"),  // Normalize line endings
                message.replaceAll("\\s+", " ")  // Normalize whitespace
            };

            for (int variantIndex = 0; variantIndex < messageVariants.length; variantIndex++) {
                String testMessage = messageVariants[variantIndex];
                System.out.println("\n--- Trying message variant " + variantIndex + " ---");
                System.out.println("Test message: " + testMessage);
                System.out.println("Test message length: " + testMessage.length());

                try {
                    // Chuẩn bị message theo format của Ethereum personal_sign
                    byte[] prefix = ("\u0019Ethereum Signed Message:\n" + testMessage.length())
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    byte[] msgBytes = testMessage.getBytes(java.nio.charset.StandardCharsets.UTF_8);

                    // Ghép prefix + message
                    byte[] fullMessageBytes = new byte[prefix.length + msgBytes.length];
                    System.arraycopy(prefix, 0, fullMessageBytes, 0, prefix.length);
                    System.arraycopy(msgBytes, 0, fullMessageBytes, prefix.length, msgBytes.length);

                    // Hash với Keccak256
                    byte[] msgHash = Hash.sha3(fullMessageBytes);

                    System.out.println("Prefix (hex): " + Numeric.toHexString(prefix));
                    System.out.println("Message hash: " + Numeric.toHexString(msgHash));

                    // Tạo ECDSASignature
                    ECDSASignature sig = new ECDSASignature(
                            new BigInteger(1, r),
                            new BigInteger(1, s)
                    );

                    // Thử recover với cả 2 giá trị recovery ID (0 và 1)
                    for (int recId = 0; recId < 2; recId++) {
                        try {
                            BigInteger publicKey = Sign.recoverFromSignature(recId, sig, msgHash);

                            if (publicKey != null) {
                                String recoveredAddress = "0x" + Keys.getAddress(publicKey);
                                System.out.println("Recovered address (variant=" + variantIndex + ", recId=" + recId + "): " + recoveredAddress);

                                if (recoveredAddress.equalsIgnoreCase(walletAddress)) {
                                    System.out.println("✅ SIGNATURE VERIFIED SUCCESSFULLY! (variant=" + variantIndex + ", recId=" + recId + ")");
                                    return true;
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("Recovery failed for variant=" + variantIndex + ", recId=" + recId + ": " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Variant " + variantIndex + " failed: " + e.getMessage());
                }
            }

            System.out.println("\n❌ SIGNATURE VERIFICATION FAILED - Address mismatch after all attempts");
            System.out.println("Expected: " + walletAddress.toLowerCase());
            return false;

        } catch (Exception e) {
            System.out.println("❌ EXCEPTION during signature verification:");
            e.printStackTrace();
            return false;
        }
    }

    // ========== TÌM KIẾM USER ==========
    public User findByStudentId(String studentId) {
        return userRepository.findByStudentId(studentId).orElse(null);
    }

    public User findByWalletAddress(String walletAddress) {
        return userRepository.findByWalletAddress(walletAddress.toLowerCase()).orElse(null);
    }

    public User findByEmailOrStudentId(String identifier) {
        return userRepository.findByEmailOrStudentId(identifier, identifier).orElse(null);
    }

    // ========== KIỂM TRA TỒN TẠI ==========
    public boolean isWalletExists(String walletAddress) {
        return userRepository.existsByWalletAddress(walletAddress.toLowerCase());
    }

    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean isStudentIdExists(String studentId) {
        return userRepository.existsByStudentId(studentId);
    }

    // ========== CẬP NHẬT USER ==========
    @Transactional
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // ========== XÓA USER ==========
    @Transactional
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    // ========== VÔ HIỆU HÓA TÀI KHOẢN ==========
    @Transactional
    public void disableUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    // ========== KÍCH HOẠT TÀI KHOẢN ==========
    @Transactional
    public void enableUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));
        user.setIsActive(true);
        userRepository.save(user);
    }
}
