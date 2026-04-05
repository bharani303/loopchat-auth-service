package com.example.usermicroservice.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OtpService {

    private Map<String, String> otpStorage = new HashMap<>();
    private Set<String> verifiedEmails = new HashSet<>();

    @Autowired
    private EmailService emailService;

    // 🔹 SEND OTP
    public String sendOtp(String email) {

        // 🔥 Generate new OTP
        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        // 🔥 Replace old OTP
        otpStorage.put(email, otp);

        // 🔥 Send email again
        emailService.sendOtpEmail(email, otp);

        System.out.println("New OTP for " + email + " is: " + otp);

        return "OTP sent successfully";
    }

    // 🔹 VERIFY OTP
    public String verifyOtp(String email, String otp) {

        String storedOtp = otpStorage.get(email);

        if (storedOtp == null || !storedOtp.equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        otpStorage.remove(email);
        verifiedEmails.add(email);

        return "OTP verified successfully";
    }

    // 🔹 CHECK VERIFIED
    public boolean isVerified(String email) {
        return verifiedEmails.contains(email);
    }

    // 🔹 CLEAR AFTER REGISTER
    public void clear(String email) {
        verifiedEmails.remove(email);
    }
}