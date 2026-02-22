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

import com.example.medicare.DTO.DoctorDTO;
import com.example.medicare.DTO.DoctorLeaveDTO;
import com.example.medicare.model.Appointment;
import com.example.medicare.model.Availability;
import com.example.medicare.model.DoctorLeave;
import com.example.medicare.model.User;
import com.example.medicare.service.AppointmentService;
import com.example.medicare.service.AvailabilityService;
import com.example.medicare.service.DoctorLeaveService;
import com.example.medicare.service.DoctorService;
import com.example.medicare.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
@Tag(name = "Doctor Management", description = "APIs for doctor functionalities")
@SecurityRequirement(name = "bearerAuth")
public class DoctorController {
    
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final AvailabilityService availabilityService;
    private final DoctorLeaveService doctorLeaveService;
    private final PatientService patientService;
    
    @GetMapping("/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get appointments", description = "Get all appointments for the authenticated doctor")
    public ResponseEntity<?> getAppointments() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            List<Appointment> appointments = appointmentService.getCurrentUserAppointments(auth.getName());
            return ResponseEntity.ok(appointments);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Confirm appointment", description = "Confirm a pending appointment")
    public ResponseEntity<?> confirmAppointment(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Appointment appointment = appointmentService.confirmAppointmentForCurrentUser(id, auth.getName());
            return ResponseEntity.ok(appointment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}/cancel")
    @PreAuthorize("hasRole('DOCTOR')")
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
    
    @PostMapping("/availability")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add availability", description = "Add a new availability slot")
    public ResponseEntity<?> addAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            Availability availability = availabilityService.createAvailabilitySlot(currentDoctor.getId(), startTime, endTime);
            return ResponseEntity.status(HttpStatus.CREATED).body(availability);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/availability/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update availability", description = "Update an availability slot")
    public ResponseEntity<?> updateAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            availabilityService.deleteAvailabilitySlot(id, doctorService.getCurrentDoctor().getId());
            Availability availability = availabilityService.createAvailabilitySlot(
                doctorService.getCurrentDoctor().getId(), 
                startTime, 
                endTime
            );
            return ResponseEntity.ok(availability);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @DeleteMapping("/availability/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete availability", description = "Delete an availability slot")
    public ResponseEntity<?> deleteAvailability(@PathVariable Long id) {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            availabilityService.deleteAvailabilitySlot(id, currentDoctor.getId());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/leave")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add leave", description = "Add a new leave period")
    public ResponseEntity<?> addLeave(@Valid @RequestBody DoctorLeaveDTO leaveDTO) {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            DoctorLeave leave = doctorLeaveService.createLeave(currentDoctor.getId(), leaveDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(leave);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @DeleteMapping("/leave/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete leave", description = "Delete a leave period")
    public ResponseEntity<?> deleteLeave(@PathVariable Long id) {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            doctorLeaveService.deleteLeave(id, currentDoctor.getId());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PutMapping("/profile")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update profile", description = "Update doctor profile information")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody DoctorDTO doctorDTO) {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            User updatedDoctor = doctorService.updateDoctorProfile(currentDoctor.getId(), doctorDTO);
            return ResponseEntity.ok(updatedDoctor);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/patients")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get patients", description = "Get list of all patients who have appointments with the doctor")
    public ResponseEntity<?> getPatients() {
        try {
            User currentDoctor = doctorService.getCurrentDoctor();
            List<User> patients = patientService.getPatientsByDoctor(currentDoctor.getId());
            return ResponseEntity.ok(patients);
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
