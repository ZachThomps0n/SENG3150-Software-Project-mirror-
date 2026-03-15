package com.project.software_project.entities;

import lombok.*;
import jakarta.persistence.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@Entity
@Table(name = "users", catalog = "user_information")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "password")
    private String password;

    @Column(name = "provider", nullable = false)
    private String provider; // e.g., "GOOGLE"

    // (Google unique ID)
    @Column(name = "google_sub", nullable = false, unique = true)
    private String googleSub;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @PrimaryKeyJoinColumn
    private User_info userInfo;
}