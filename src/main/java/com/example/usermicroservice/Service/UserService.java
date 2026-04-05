package com.example.usermicroservice.Service;

import com.example.usermicroservice.dto.*;
import com.example.usermicroservice.model.User;
import com.example.usermicroservice.Repository.UserRepository;
import com.example.usermicroservice.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private OtpService otpService; // ✅ NEW

    // 🔹 REGISTER (WITH OTP CHECK)
    public User register(RegisterRequest request) {

        // ✅ OTP verification check
        if (!otpService.isVerified(request.getEmail())) {
            throw new RuntimeException("Please verify OTP before registering");
        }

        // 🔴 CHECK USERNAME
        if (repo.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // 🔴 CHECK EMAIL
        if (repo.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // 🔴 CHECK PHONE
        if (repo.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        user.setGender(request.getGender());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setBio("Hey there! I am using LoopChat.");
        user.setProfileImage("https://ui-avatars.com/api/?name=" + request.getUsername() + "&background=random&color=fff");

        // 🔥 clear OTP verification after use
        otpService.clear(request.getEmail());

        return repo.save(user);
    }

    // 🔹 LOGIN (JWT)
    public AuthResponse login(LoginRequest request) {

        User user = repo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                "Login successful",
                user.getUsername(),
                user.getEmail()
        );
    }

    // 🔹 COMPLETE PROFILE (FIRST TIME)
    public String completeProfile(ProfileRequest request) {

        User user = repo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getProfileImage() != null) {
            user.setProfileImage(request.getProfileImage());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getAiEnabled() != null) {
            user.setAiEnabled(request.getAiEnabled());
        }

        repo.save(user);

        return "Profile completed successfully";
    }

    // 🔹 UPDATE PROFILE (ANYTIME)
    public String updateProfile(ProfileRequest request) {

        User user = repo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getProfileImage() != null) {
            user.setProfileImage(request.getProfileImage());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getAiEnabled() != null) {
            user.setAiEnabled(request.getAiEnabled());
        }

        repo.save(user);

        return "Profile updated successfully";
    }
    public String resetPassword(ForgotPasswordRequest request) {

        // 🔴 check OTP verified
        if (!otpService.isVerified(request.getEmail())) {
            throw new RuntimeException("Please verify OTP first");
        }

        User user = repo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(encoder.encode(request.getNewPassword()));

        repo.save(user);

        // 🔥 clear OTP after use
        otpService.clear(request.getEmail());

        return "Password reset successful";
    }




    public List<UserResponse> searchUsers(String username) {

        return repo.findByUsernameContainingIgnoreCase(username)
                .stream()
                .map(user -> new UserResponse(
                        user.getUsername(),
                        user.getEmail(),
                        user.getProfileImage(),
                        user.getBio(),
                        user.isAiEnabled()
                ))
                .toList();
    }

    public UserResponse getUserProfile(String identifier) {
        User user = repo.findByEmail(identifier)
                .or(() -> repo.findByUsername(identifier))
                .orElseThrow(() -> new RuntimeException("User not found: " + identifier));
                
        return new UserResponse(
                user.getUsername(),
                user.getEmail(),
                user.getProfileImage(),
                user.getBio(),
                user.isAiEnabled()
        );
    }
}