package com.example.usermicroservice.dto;

import lombok.Data;

@Data
public class RegisterRequest {

    private String username;

    private String email;

    private String phoneNumber;

    private String dateOfBirth; // format: YYYY-MM-DD

    private String gender; // MALE or FEMALE

    private String password;
}