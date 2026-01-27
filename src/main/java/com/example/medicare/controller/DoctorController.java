package com.example.medicare.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.medicare.DTO.DoctorDTO;
import com.example.medicare.model.User;
import com.example.medicare.service.DoctorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctor Management", description = "APIs for managing doctors")
public class DoctorController {
    
    private final DoctorService doctorService;
    
    @GetMapping
    @Operation(summary = "Get all doctors", description = "Retrieve a list of all doctors")
    public ResponseEntity<List<User>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by ID", description = "Retrieve a specific doctor by their ID")
    public ResponseEntity<User> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }
    
    @GetMapping("/specialty/{specialty}")
    @Operation(summary = "Get doctors by specialty", description = "Retrieve all doctors with a specific specialty")
    public ResponseEntity<List<User>> getDoctorsBySpecialty(@PathVariable String specialty) {
        return ResponseEntity.ok(doctorService.getDoctorsBySpecialty(specialty));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search doctors", description = "Search doctors by name or specialty")
    public ResponseEntity<List<User>> searchDoctors(@RequestParam String query) {
        return ResponseEntity.ok(doctorService.searchDoctors(query));
    }
    
    @GetMapping("/specialties")
    @Operation(summary = "Get all specialties", description = "Retrieve a list of all available doctor specialties")
    public ResponseEntity<List<String>> getAllSpecialties() {
        return ResponseEntity.ok(doctorService.getAllSpecialties());
    }
    
    @PutMapping("/{id}/profile")
    @PreAuthorize("hasRole('DOCTOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Update doctor profile", 
        description = "Update doctor profile information. Doctors can only update their own profile."
    )
    public ResponseEntity<?> updateDoctorProfile(
            @PathVariable Long id,
            @Valid @RequestBody DoctorDTO doctorDTO) {
        try {
            User updatedDoctor = doctorService.updateDoctorProfile(id, doctorDTO);
            return ResponseEntity.ok(updatedDoctor);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get current doctor profile", description = "Get the profile of the currently authenticated doctor")
    public ResponseEntity<User> getCurrentDoctorProfile() {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            return ResponseEntity.ok(currentDoctor);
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
