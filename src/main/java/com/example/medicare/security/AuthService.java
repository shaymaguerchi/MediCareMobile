package com.example.medicare.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicare.DTO.AuthResponse;
import com.example.medicare.DTO.LoginRequest;
import com.example.medicare.DTO.RegisterDoctorRequest;
import com.example.medicare.DTO.RegisterPatientRequest;
import com.example.medicare.DTO.ResetPasswordRequest;
import com.example.medicare.model.Role;
import com.example.medicare.model.User;
import com.example.medicare.repository.UserRepository;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public AuthResponse registerDoctor(RegisterDoctorRequest request) {
        try {
            System.out.println("Starting doctor registration for email: " + request.getEmail());
            
            // Vérifier que les dépendances sont injectées
            if (userRepository == null) {
                throw new RuntimeException("UserRepository is null - dependency injection failed");
            }
            if (jwtUtil == null) {
                throw new RuntimeException("JwtUtil is null - dependency injection failed");
            }
            
            System.out.println("Dependencies are properly injected");
            
            // Check if user already exists
            boolean emailExists = userRepository.existsByEmail(request.getEmail());
            System.out.println("Email exists check completed: " + emailExists);
            
            if (emailExists) {
                System.err.println("Email already exists: " + request.getEmail());
                throw new RuntimeException("Email already exists");
            }
            
            System.out.println("Email is available, creating doctor...");
            
            // Create new doctor
            User doctor = new User();
            doctor.setUserName(request.getUserName());
            doctor.setEmail(request.getEmail());
            doctor.setPassword(request.getPassword()); // Mot de passe en clair
            doctor.setRole(Role.DOCTOR);
            doctor.setSpecialty(request.getSpecialty());
            doctor.setPhone(request.getPhone());
            doctor.setAddress(request.getAddress());
            
            System.out.println("Doctor object created, saving to database...");
            
            // Save doctor to database
            User savedDoctor = userRepository.save(doctor);
            
            System.out.println("Doctor saved with ID: " + savedDoctor.getId());
            
            // Generate JWT token
            String token = jwtUtil.generateToken(savedDoctor.getEmail());
            
            System.out.println("JWT token generated successfully");
            
            return new AuthResponse(
                    token,
                    savedDoctor.getId(),
                    savedDoctor.getEmail(),
                    savedDoctor.getUserName(),
                    savedDoctor.getRole()
            );
        } catch (Exception e) {
            System.err.println("Error in registerDoctor: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        }
    }
    
    public AuthResponse registerPatient(RegisterPatientRequest request) {
        try {
            System.out.println("Starting patient registration for email: " + request.getEmail());
            
            // Check if user already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            
            // Create new patient
            User patient = new User();
            patient.setUserName(request.getUserName());
            patient.setEmail(request.getEmail());
            patient.setPassword(request.getPassword()); // Mot de passe en clair
            patient.setRole(Role.PATIENT);
            patient.setPhone(request.getPhone());
            patient.setAddress(request.getAddress());
            patient.setDateOfBirth(request.getDateOfBirth());
            patient.setGender(request.getGender());
            
            // Save patient to database
            User savedPatient = userRepository.save(patient);
            
            // Generate JWT token
            String token = jwtUtil.generateToken(savedPatient.getEmail());
            
            return new AuthResponse(
                    token,
                    savedPatient.getId(),
                    savedPatient.getEmail(),
                    savedPatient.getUserName(),
                    savedPatient.getRole()
            );
        } catch (Exception e) {
            System.err.println("Error in registerPatient: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        }
    }
    
    public AuthResponse login(LoginRequest request) {
        try {
            System.out.println("Starting login for email: " + request.getEmail());
            
            // Find user in database
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Vérifier le mot de passe en clair
            if (!user.getPassword().equals(request.getPassword())) {
                throw new RuntimeException("Invalid email or password");
            }
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getEmail());
            
            return new AuthResponse(
                    token,
                    user.getId(),
                    user.getEmail(),
                    user.getUserName(),
                    user.getRole()
            );
        } catch (Exception e) {
            System.err.println("Error in login: " + e.getMessage());
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }
    
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        try {
            System.out.println("Starting password reset for email: " + request.getEmail());
            
            // Vérifier que les mots de passe correspondent
            if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
                throw new RuntimeException("New password and confirm password do not match");
            }
            
            // Trouver l'utilisateur
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));
            
            // Mettre à jour le mot de passe (en clair)
            user.setPassword(request.getNewPassword());
            userRepository.save(user);
            
            System.out.println("Password reset successfully for user: " + user.getEmail());
            
            return "Password reset successfully";
        } catch (Exception e) {
            System.err.println("Error in resetPassword: " + e.getMessage());
            throw new RuntimeException("Password reset failed: " + e.getMessage(), e);
        }
    }
}