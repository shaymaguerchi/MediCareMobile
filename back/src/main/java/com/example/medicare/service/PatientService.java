package com.example.medicare.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicare.DTO.PatientDTO;
import com.example.medicare.model.Role;
import com.example.medicare.model.Status;
import com.example.medicare.model.User;
import com.example.medicare.repository.AppointmentRepository;
import com.example.medicare.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientService {
    
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    
    @Transactional(readOnly = true)
    public List<User> getAllPatients() {
        return userRepository.findByRole(Role.PATIENT);
    }
    
    @Transactional(readOnly = true)
    public User getPatientById(Long id) {
        User patient = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
        
        if (patient.getRole() != Role.PATIENT) {
            throw new RuntimeException("User is not a patient");
        }
        
        // Vérifier les permissions d'accès
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Si c'est un patient, il ne peut voir que son propre profil
        if (currentUser.getRole() == Role.PATIENT && !currentUser.getId().equals(id)) {
            throw new RuntimeException("You can only access your own profile");
        }
        
        return patient;
    }
    
    @Transactional
    public User updatePatientProfile(Long patientId, PatientDTO patientDTO) {
        // Vérifier que l'utilisateur connecté est bien le patient concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(patientId)) {
            throw new RuntimeException("You can only update your own profile");
        }
        
        User patient = getPatientById(patientId);
        
        // Vérifier que l'email n'est pas déjà utilisé par un autre utilisateur
        if (patientDTO.getEmail() != null && !patientDTO.getEmail().equals(patient.getEmail())) {
            if (userRepository.existsByEmail(patientDTO.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            patient.setEmail(patientDTO.getEmail());
        }
        
        // Mettre à jour les champs
        if (patientDTO.getUserName() != null) {
            patient.setUserName(patientDTO.getUserName());
        }
        if (patientDTO.getDateOfBirth() != null) {
            patient.setDateOfBirth(patientDTO.getDateOfBirth());
        }
        if (patientDTO.getGender() != null) {
            patient.setGender(patientDTO.getGender());
        }
        if (patientDTO.getPhone() != null) {
            patient.setPhone(patientDTO.getPhone());
        }
        if (patientDTO.getAddress() != null) {
            patient.setAddress(patientDTO.getAddress());
        }
        
        return userRepository.save(patient);
    }
    
    @Transactional(readOnly = true)
    public User getCurrentPatient() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() != Role.PATIENT) {
            throw new RuntimeException("Current user is not a patient");
        }
        
        return currentUser;
    }
    
    @Transactional(readOnly = true)
    public List<User> getPatientsByDoctor(Long doctorId) {
        User doctor = userRepository.findById(doctorId)
            .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + doctorId));
        
        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("User is not a doctor");
        }
        
        return appointmentRepository.findPatientsByDoctor(doctor);
    }
    
    @Transactional(readOnly = true)
    public List<User> getPatientsByDoctorAndStatus(Long doctorId, Status status) {
        User doctor = userRepository.findById(doctorId)
            .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + doctorId));
        
        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("User is not a doctor");
        }
        
        return appointmentRepository.findPatientsByDoctorAndStatus(doctor, status);
    }
}
