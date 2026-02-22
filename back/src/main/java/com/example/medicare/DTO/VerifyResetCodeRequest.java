package com.example.medicare.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyResetCodeRequest {
    private String email;
    private String resetCode;
    private String newPassword;
    private String confirmNewPassword;
}
