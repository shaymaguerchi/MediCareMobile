package com.example.medicare.DTO;

import com.example.medicare.model.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    
    private String token;
    private Long userId;
    private String email;
    private String userName;
    private Role role;
    private String message;
    
    public AuthResponse(String token, Long userId, String email, String userName, Role role) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.userName = userName;
        this.role = role;
    }
}
