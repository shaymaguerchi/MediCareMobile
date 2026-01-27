package com.example.medicare.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.medicare.DTO.PatientDTO;
import com.example.medicare.model.User;
import com.example.medicare.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "APIs for managing patients")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {
    
    private final PatientService patientService;
    
    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get all patients", description = "Retrieve a list of all patients (DOCTOR role required)")
    public ResponseEntity<List<User>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('PATIENT')")
    @Operation(summary = "Get patient by ID", description = "Retrieve a specific patient by their ID")
    public ResponseEntity<User> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }
    
    @PutMapping("/{id}/profile")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(
        summary = "Update patient profile", 
        description = "Update patient profile information. Patients can only update their own profile."
    )
    public ResponseEntity<?> updatePatientProfile(
            @PathVariable Long id,
            @Valid @RequestBody PatientDTO patientDTO) {
        try {
            User updatedPatient = patientService.updatePatientProfile(id, patientDTO);
            return ResponseEntity.ok(updatedPatient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get current patient profile", description = "Get the profile of the currently authenticated patient")
    public ResponseEntity<User> getCurrentPatientProfile() {
        try {
            User currentPatient = patientService.getCurrentPatient();
            return ResponseEntity.ok(currentPatient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Inner class for error response
    private static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
