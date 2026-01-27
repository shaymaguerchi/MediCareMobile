package com.example.medicare.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicare.DTO.DoctorDTO;
import com.example.medicare.model.Role;
import com.example.medicare.model.User;
import com.example.medicare.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DoctorService {
    
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public List<User> getAllDoctors() {
        return userRepository.findByRole(Role.DOCTOR);
    }
    
    @Transactional(readOnly = true)
    public User getDoctorById(Long id) {
        User doctor = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
        
        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("User is not a doctor");
        }
        
        return doctor;
    }
    
    @Transactional(readOnly = true)
    public List<User> getDoctorsBySpecialty(String specialty) {
        return userRepository.findDoctorsBySpecialty(specialty);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchDoctors(String search) {
        return userRepository.searchDoctors(search);
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllSpecialties() {
        return userRepository.findAllSpecialties();
    }
    
    @Transactional
    public User updateDoctorProfile(Long doctorId, DoctorDTO doctorDTO) {
        // Vérifier que l'utilisateur connecté est bien le médecin concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(doctorId)) {
            throw new RuntimeException("You can only update your own profile");
        }
        
        User doctor = getDoctorById(doctorId);
        
        // Vérifier que l'email n'est pas déjà utilisé par un autre utilisateur
        if (doctorDTO.getEmail() != null && !doctorDTO.getEmail().equals(doctor.getEmail())) {
            if (userRepository.existsByEmail(doctorDTO.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            doctor.setEmail(doctorDTO.getEmail());
        }
        
        // Mettre à jour les champs
        if (doctorDTO.getUserName() != null) {
            doctor.setUserName(doctorDTO.getUserName());
        }
        if (doctorDTO.getSpecialty() != null) {
            doctor.setSpecialty(doctorDTO.getSpecialty());
        }
        if (doctorDTO.getPhone() != null) {
            doctor.setPhone(doctorDTO.getPhone());
        }
        if (doctorDTO.getAddress() != null) {
            doctor.setAddress(doctorDTO.getAddress());
        }
        
        return userRepository.save(doctor);
    }
    
    @Transactional(readOnly = true)
    public User getCurrentDoctor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Current user is not a doctor");
        }
        
        return currentUser;
    }
}
