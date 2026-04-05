package com.example.usermicroservice.Controller;

import com.example.usermicroservice.Service.OtpService;
import com.example.usermicroservice.dto.*;
import com.example.usermicroservice.model.User;
import com.example.usermicroservice.Service.UserService;
import com.example.usermicroservice.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService service;

    @Autowired
    private JwtUtil jwtUtil;

    // 🔹 REGISTER API
    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest request) {
        return service.register(request);
    }

    // 🔹 LOGIN API
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest requests) {
        return service.login(requests);
    }

    @PutMapping("/complete-profile")
    public String completeProfile(@RequestBody ProfileRequest request) {
        return service.completeProfile(request);
    }
    @PutMapping("/update-profile")
    public String updateProfile(@RequestBody ProfileRequest request) {
        return service.updateProfile(request);
    }
    @Autowired
    private OtpService otpService;

    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam String email) {
        return otpService.sendOtp(email);
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email, @RequestParam String otp) {
        return otpService.verifyOtp(email, otp);
    }
    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return service.resetPassword(request);
    }

    @GetMapping("/search")
    public List<UserResponse> searchUsers(@RequestParam String username) {
        return service.searchUsers(username);
    }

    @GetMapping("/profile")
    public UserResponse getUserProfile(@RequestParam String identifier) {
        return service.getUserProfile(identifier);
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return service.getUserProfile(email);
    }
}