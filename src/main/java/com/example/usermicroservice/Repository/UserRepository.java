package com.example.usermicroservice.Repository;

import com.example.usermicroservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email (used for login)
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    List<User> findByUsernameContainingIgnoreCase(String username);

    // Check if email already exists (used in register)
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    // Check if phone number already exists (optional but good)
    boolean existsByPhoneNumber(String phoneNumber);
}