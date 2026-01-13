package org.example.hethongbophieu.repository;

import org.example.hethongbophieu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailOrStudentId(String email, String studentId);

    Optional<User> findByWalletAddress(String walletAddress);

    Optional<User> findByStudentId(String studentId);

    boolean existsByWalletAddress(String walletAddress);

    boolean existsByEmail(String email);

    boolean existsByStudentId(String studentId);
}
