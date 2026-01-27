package com.example.medicare.controller;

import com.example.medicare.DTO.AvailabilityDTO;
import com.example.medicare.model.Availability;
import com.example.medicare.service.AvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
@Tag(name = "Availability Management", description = "APIs for managing doctor availability slots")
@SecurityRequirement(name = "Bearer Authentication")
public class AvailabilityController {
    
    private final AvailabilityService availabilityService;
    
    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get doctor availabilities", description = "Retrieve all availability slots for a specific doctor")
    public ResponseEntity<List<AvailabilityDTO>> getDoctorAvailabilities(@PathVariable Long doctorId) {
        return ResponseEntity.ok(availabilityService.getDoctorAvailabilities(doctorId));
    }
    
    @GetMapping("/doctor/{doctorId}/available")
    @Operation(summary = "Get available slots", description = "Retrieve available slots for a specific doctor from a given date")
    public ResponseEntity<List<AvailabilityDTO>> getAvailableSlotsByDoctor(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate) {
        return ResponseEntity.ok(availabilityService.getAvailableSlotsByDoctor(doctorId, fromDate));
    }
    
    @GetMapping("/doctor/{doctorId}/range")
    @Operation(summary = "Get availability by date range", description = "Retrieve doctor availability within a specific date range")
    public ResponseEntity<List<AvailabilityDTO>> getDoctorAvailabilityByDateRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(availabilityService.getDoctorAvailabilityByDateRange(doctorId, startDate, endDate));
    }
    
    @PostMapping("/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Create availability slot", description = "Create a new availability slot (DOCTOR role required)")
    public ResponseEntity<Availability> createAvailabilitySlot(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(availabilityService.createAvailabilitySlot(doctorId, startTime, endTime));
    }
    
    @DeleteMapping("/{availabilityId}/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete availability slot", description = "Delete an availability slot (DOCTOR role required)")
    public ResponseEntity<Void> deleteAvailabilitySlot(
            @PathVariable Long availabilityId,
            @PathVariable Long doctorId) {
        availabilityService.deleteAvailabilitySlot(availabilityId, doctorId);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{availabilityId}/mark-unavailable")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark slot as unavailable", description = "Mark an availability slot as unavailable (DOCTOR role required)")
    public ResponseEntity<Availability> markAsUnavailable(@PathVariable Long availabilityId) {
        return ResponseEntity.ok(availabilityService.markAsUnavailable(availabilityId));
    }
    
    @PutMapping("/{availabilityId}/mark-available")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark slot as available", description = "Mark an availability slot as available (DOCTOR role required)")
    public ResponseEntity<Availability> markAsAvailable(@PathVariable Long availabilityId) {
        return ResponseEntity.ok(availabilityService.markAsAvailable(availabilityId));
    }
}
