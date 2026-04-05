package com.example.usermicroservice.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class EmailService {

    @Value("${resend.api.key}")
    private String apiKey;

    public void sendOtpEmail(String toEmail, String otp) {

        try {
            System.out.println("📧 Sending OTP to: " + toEmail);

            // 🔥 HTML TEMPLATE (YOUR DESIGN)
            String htmlTemplate = """
<div style="background:#eef2ff; padding:40px 0; font-family:Arial, sans-serif;">
  <div style="max-width:520px; margin:auto; border-radius:16px; overflow:hidden; box-shadow:0 10px 30px rgba(0,0,0,0.1);">

    <div style="background: linear-gradient(135deg, #5B21B6, #D946EF); padding: 20px 15px; text-align: center;">
      <img src="https://res.cloudinary.com/dzysufcjg/image/upload/v1775392389/logo_f7hevd.png" style="width:90px; margin-bottom:8px;" />
      <h1 style="color:#ffffff; margin:0; font-size:20px;">LoopChat</h1>
      <p style="color:#E9D5FF; font-size:12px;">Real-time Conversations</p>
    </div>

    <div style="background:#f9fafb; padding:30px 20px; text-align:center;">
      <div style="background:white; border-radius:12px; padding:30px 20px; box-shadow:0 6px 18px rgba(0,0,0,0.08);">

        <h2 style="margin:0; color:#111827;">Welcome to LoopChat 🚀</h2>

        <p style="font-size:14px; color:#6B7280; margin-top:12px;">
          LoopChat is a modern real-time messaging platform designed for seamless communication.
        </p>

        <h3 style="margin-top:20px;">Verify Your Account 🔐</h3>

        <p style="font-size:14px; color:#6B7280;">
          Use the OTP below to complete your login.
        </p>

        <div style="margin:25px 0; padding:15px 25px; background:linear-gradient(135deg,#5B21B6,#D946EF); border-radius:10px; display:inline-block;">
          <span style="font-size:30px; font-weight:bold; letter-spacing:6px; color:#ffffff;">
            {{OTP}}
          </span>
        </div>

        <p style="font-size:13px; color:#9CA3AF;">
          ⏳ This code expires in 5 minutes
        </p>

        <p style="font-size:13px; color:#6B7280; margin-top:20px;">
          If you didn’t request this code, you can safely ignore this email.
        </p>

        <p style="font-size:12px; color:#9CA3AF; margin-top:25px;">
          Developed by <b>Bharanidharan</b><br>
          🌐 <a href="https://bharanidharan.dev" style="color:#4F46E5;">bharanidharan.dev</a>
        </p>

      </div>
    </div>

    <div style="background: linear-gradient(135deg, #1E1B4B, #4F46E5); padding: 25px 15px; text-align: center;">
      <img src="https://res.cloudinary.com/dzysufcjg/image/upload/v1775392389/logo_f7hevd.png" style="width:70px; margin-bottom:10px;" />

      <p style="font-size:12px; color:#E0E7FF;">
        You're receiving this email because you signed up for LoopChat.
      </p>

      <p style="font-size:11px; color:#C7D2FE;">
        🔐 Your security is our priority
      </p>

      <p style="font-size:11px; color:#A5B4FC;">
        © 2026 LoopChat. All rights reserved.
      </p>
    </div>

  </div>
</div>
""";

            // 🔥 Replace OTP
            String finalHtml = htmlTemplate.replace("{{OTP}}", otp);

            // 🔥 FIX JSON (IMPORTANT)
            String escapedHtml = finalHtml
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "")
                    .replace("\r", "");

            String json = "{"
                    + "\"from\":\"LoopChat <onboarding@bharanidharan.dev>\","
                    + "\"to\":[\"" + toEmail + "\"],"
                    + "\"subject\":\"🔐 Your LoopChat OTP Code\","
                    + "\"html\":\"" + escapedHtml + "\""
                    + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📩 Resend Response Code: " + response.statusCode());
            System.out.println("📩 Resend Response Body: " + response.body());
            System.out.println("OTP: " + otp);

        } catch (Exception e) {
            System.out.println("❌ Email sending failed");
            e.printStackTrace();
        }
    }
}