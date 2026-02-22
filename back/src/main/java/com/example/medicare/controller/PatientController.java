package com.example.medicare.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.medicare.DTO.CreateAppointmentRequest;
import com.example.medicare.DTO.PatientDTO;
import com.example.medicare.model.Appointment;
import com.example.medicare.model.User;
import com.example.medicare.service.AppointmentService;
import com.example.medicare.service.DoctorService;
import com.example.medicare.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "APIs for patient functionalities")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {
    
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    
    @GetMapping("/doctors")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get all doctors", description = "Get list of all available doctors")
    public ResponseEntity<?> getAllDoctors() {
        try {
            List<User> doctors = doctorService.getAllDoctors();
            return ResponseEntity.ok(doctors);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/doctors/search")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Search doctors", description = "Search doctors by name or specialty")
    public ResponseEntity<?> searchDoctors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String speciality) {
        try {
            List<User> doctors;
            
            if (speciality != null && !speciality.isEmpty()) {
                doctors = doctorService.getDoctorsBySpecialty(speciality);
            } else if (name != null && !name.isEmpty()) {
                doctors = doctorService.searchDoctors(name);
            } else {
                doctors = doctorService.getAllDoctors();
            }
            
            return ResponseEntity.ok(doctors);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Create appointment", description = "Create a new appointment with a doctor")
    public ResponseEntity<?> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.createAppointmentForCurrentUser(request, auth.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update appointment date", description = "Update the date of an existing appointment")
    public ResponseEntity<?> updateAppointment(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newDate) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.updateAppointmentDateForCurrentUser(id, newDate, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @DeleteMapping("/appointments/{id}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Delete appointment", description = "Delete an appointment")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            appointmentService.deleteAppointmentForCurrentUser(id, auth.getName());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Cancel appointment", description = "Cancel an appointment")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.cancelAppointmentForCurrentUser(id, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get appointment history", description = "Get all past and current appointments")
    public ResponseEntity<?> getHistory() {
        try {
            User currentPatient = patientService.getCurrentPatient();
            List<Appointment> appointments = appointmentService.getPatientAppointments(currentPatient.getId());
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/profile")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update profile", description = "Update patient profile information")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody PatientDTO patientDTO) {
        try {
            User currentPatient = patientService.getCurrentPatient();
            User updatedPatient = patientService.updatePatientProfile(currentPatient.getId(), patientDTO);
            return ResponseEntity.ok(updatedPatient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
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
