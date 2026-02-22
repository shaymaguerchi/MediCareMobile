package com.example.medicare.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class DoctorDTO {

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String userName;
    
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Specialty is required for doctors")
    private String specialty;

    private String phone;

    private String address;
}
