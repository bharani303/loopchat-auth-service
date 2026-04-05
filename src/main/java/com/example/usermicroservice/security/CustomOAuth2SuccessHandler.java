package com.example.usermicroservice.security;

import com.example.usermicroservice.Repository.UserRepository;
import com.example.usermicroservice.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture"); // Use Google attribute for profile picture

        if (email == null) {
            throw new RuntimeException("Email not found in OAuth2 login provider");
        }

        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isEmpty()) {
            User newUser = new User();
            newUser.setEmail(email);
            // Default username if name is not available
            newUser.setUsername(name != null ? name : email.split("@")[0]);
            newUser.setProfileImage(picture != null ? picture : "https://ui-avatars.com/api/?name=" + (name != null ? name : "User") + "&background=random&color=fff");
            newUser.setBio("Hey there! I am using LoopChat.");
            userRepository.save(newUser);
        }

        String token = jwtUtil.generateToken(email);

        // Redirect to frontend with token
        // Replace with your actual frontend URL
        response.sendRedirect("http://localhost:5173/oauth2/callback?token=" + token);
    }
}
