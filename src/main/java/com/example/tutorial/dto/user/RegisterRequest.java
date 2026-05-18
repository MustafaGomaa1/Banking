package com.example.tutorial.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class RegisterRequest {
    private String username;
    private String fullName;
    private String email;
    private String password;
}
