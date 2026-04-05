package com.example.usermicroservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String phoneNumber;

    @Column
    private LocalDate dateOfBirth;

    @Column
    private String gender;

    @Column
    private String password;

    private String profileImage;

    private String bio;

    @Column(nullable = false)
    private boolean aiEnabled = true;
}