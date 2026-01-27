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
import com.example.medicare.model.Appointment;
import com.example.medicare.model.Status;
import com.example.medicare.service.AppointmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Management", description = "APIs for managing medical appointments")
@SecurityRequirement(name = "bearerAuth")
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    
    @GetMapping("/{id}")
    @Operation(summary = "Get appointment by ID", description = "Retrieve a specific appointment by its ID")
    public ResponseEntity<?> getAppointmentById(@PathVariable Long id) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(id);
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor appointments", description = "Retrieve all appointments for a specific doctor (DOCTOR role required)")
    public ResponseEntity<?> getDoctorAppointments(@PathVariable Long doctorId) {
        try {
            List<Appointment> appointments = appointmentService.getDoctorAppointments(doctorId);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    @Operation(summary = "Get patient appointments", description = "Retrieve all appointments for a specific patient")
    public ResponseEntity<?> getPatientAppointments(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = appointmentService.getPatientAppointments(patientId);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/doctor/{doctorId}/status/{status}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor appointments by status", description = "Retrieve doctor appointments filtered by status")
    public ResponseEntity<?> getDoctorAppointmentsByStatus(
            @PathVariable Long doctorId,
            @PathVariable Status status) {
        try {
            List<Appointment> appointments = appointmentService.getDoctorAppointmentsByStatus(doctorId, status);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/patient/{patientId}/status/{status}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient appointments by status", description = "Retrieve patient appointments filtered by status")
    public ResponseEntity<?> getPatientAppointmentsByStatus(
            @PathVariable Long patientId,
            @PathVariable Status status) {
        try {
            List<Appointment> appointments = appointmentService.getPatientAppointmentsByStatus(patientId, status);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/doctor/{doctorId}/range")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor appointments by date range", description = "Retrieve doctor appointments within a specific date range")
    public ResponseEntity<?> getDoctorAppointmentsByDateRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Appointment> appointments = appointmentService.getDoctorAppointmentsByDateRange(doctorId, startDate, endDate);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/patient/{patientId}/upcoming")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get upcoming patient appointments", description = "Retrieve all upcoming appointments for a patient")
    public ResponseEntity<?> getUpcomingPatientAppointments(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = appointmentService.getUpcomingPatientAppointments(patientId);
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/my-appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get current patient's appointments", description = "Retrieve all appointments for the currently authenticated patient")
    public ResponseEntity<?> getMyAppointments() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            List<Appointment> appointments = appointmentService.getCurrentUserAppointments(auth.getName());
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Create appointment", description = "Create a new appointment (PATIENT role required)")
    public ResponseEntity<?> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        try {
            System.out.println("=== CREATE APPOINTMENT DEBUG ===");
            
            // Log de la requête reçue
            System.out.println("Request received: " + request);
            System.out.println("Doctor ID: " + request.getDoctorId());
            System.out.println("Appointment Date: " + request.getAppointmentDate());
            
            // Log de l'authentification
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            System.out.println("Authentication: " + auth);
            System.out.println("User email: " + auth.getName());
            System.out.println("Authorities: " + auth.getAuthorities());
            
            // Vérifier que l'utilisateur a le bon rôle
            boolean hasPatientRole = auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PATIENT"));
            System.out.println("Has PATIENT role: " + hasPatientRole);
            
            if (!hasPatientRole) {
                System.err.println("ERROR: User does not have PATIENT role");
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Access denied: PATIENT role required"));
            }
            
            System.out.println("Calling appointmentService.createAppointmentForCurrentUser...");
            
            Appointment appointment = appointmentService.createAppointmentForCurrentUser(request, auth.getName());
            
            System.out.println("Appointment created successfully: " + appointment.getIdAppointment());
            System.out.println("=== END CREATE APPOINTMENT DEBUG ===");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
        } catch (Exception e) {
            System.err.println("=== CREATE APPOINTMENT ERROR ===");
            System.err.println("Error type: " + e.getClass().getSimpleName());
            System.err.println("Error message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END CREATE APPOINTMENT ERROR ===");
            
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}/update-date")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    @Operation(summary = "Update appointment date", description = "Update the date of an existing appointment")
    public ResponseEntity<?> updateAppointmentDate(
            @PathVariable Long appointmentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newDate) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.updateAppointmentDateForCurrentUser(appointmentId, newDate, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Confirm appointment", description = "Confirm an appointment (DOCTOR role required)")
    public ResponseEntity<?> confirmAppointment(@PathVariable Long appointmentId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.confirmAppointmentForCurrentUser(appointmentId, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}/reject")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Reject appointment", description = "Reject an appointment (DOCTOR role required)")
    public ResponseEntity<?> rejectAppointment(@PathVariable Long appointmentId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.rejectAppointmentForCurrentUser(appointmentId, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}/cancel")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    @Operation(summary = "Cancel appointment", description = "Cancel an appointment")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long appointmentId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.cancelAppointmentForCurrentUser(appointmentId, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{appointmentId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    @Operation(summary = "Delete appointment", description = "Delete an appointment")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long appointmentId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            appointmentService.deleteAppointmentForCurrentUser(appointmentId, auth.getName());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    // Endpoint de test pour vérifier l'authentification
    @GetMapping("/test-auth")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Test patient authentication", description = "Test endpoint to verify patient authentication")
    public ResponseEntity<?> testPatientAuth() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            System.out.println("=== TEST AUTH DEBUG ===");
            System.out.println("Authentication: " + auth);
            System.out.println("User email: " + auth.getName());
            System.out.println("Authorities: " + auth.getAuthorities());
            
            boolean hasPatientRole = auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PATIENT"));
            System.out.println("Has PATIENT role: " + hasPatientRole);
            System.out.println("=== END TEST AUTH DEBUG ===");
            
            return ResponseEntity.ok(new TestAuthResponse(
                auth.getName(),
                auth.getAuthorities().toString(),
                hasPatientRole
            ));
        } catch (Exception e) {
            System.err.println("Error in test auth: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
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
    
    // Inner class for test auth response
    private static class TestAuthResponse {
        private String email;
        private String authorities;
        private boolean hasPatientRole;
        
        public TestAuthResponse(String email, String authorities, boolean hasPatientRole) {
            this.email = email;
            this.authorities = authorities;
            this.hasPatientRole = hasPatientRole;
        }
        
        public String getEmail() { return email; }
        public String getAuthorities() { return authorities; }
        public boolean isHasPatientRole() { return hasPatientRole; }
    }
}
