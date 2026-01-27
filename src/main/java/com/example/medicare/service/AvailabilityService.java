package com.example.medicare.service;

import com.example.medicare.DTO.AvailabilityDTO;
import com.example.medicare.model.Availability;
import com.example.medicare.model.User;
import com.example.medicare.repository.AvailabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityService {
    
    private final AvailabilityRepository availabilityRepository;
    private final DoctorService doctorService;
    
    @Transactional(readOnly = true)
    public List<AvailabilityDTO> getDoctorAvailabilities(Long doctorId) {
        User doctor = doctorService.getDoctorById(doctorId);
        List<Availability> availabilities = availabilityRepository.findByDoctor(doctor);
        return availabilities.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AvailabilityDTO> getAvailableSlotsByDoctor(Long doctorId, LocalDateTime fromDate) {
        User doctor = doctorService.getDoctorById(doctorId);
        List<Availability> availabilities = availabilityRepository.findAvailableSlotsByDoctor(doctor, fromDate);
        return availabilities.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AvailabilityDTO> getDoctorAvailabilityByDateRange(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        User doctor = doctorService.getDoctorById(doctorId);
        List<Availability> availabilities = availabilityRepository.findDoctorAvailabilityByDateRange(doctor, startDate, endDate);
        return availabilities.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public Availability createAvailabilitySlot(Long doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté ne peut créer que ses propres créneaux
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only create availability slots for yourself");
        }
        
        // Validation: startTime doit être avant endTime
        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new RuntimeException("Start time must be before end time");
        }
        
        // Validation: vérifier les chevauchements
        List<Availability> overlapping = availabilityRepository.findOverlappingAvailabilities(doctor, startTime, endTime);
        if (!overlapping.isEmpty()) {
            throw new RuntimeException("Time slot overlaps with existing availability");
        }
        
        Availability availability = new Availability();
        availability.setDoctor(doctor);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setIsAvailable(true);
        
        return availabilityRepository.save(availability);
    }
    
    @Transactional
    public void deleteAvailabilitySlot(Long availabilityId, Long doctorId) {
        Availability availability = availabilityRepository.findById(availabilityId)
            .orElseThrow(() -> new RuntimeException("Availability slot not found with id: " + availabilityId));
        
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté ne peut supprimer que ses propres créneaux
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only delete your own availability slots");
        }
        
        // Vérifier que le créneau appartient bien au médecin
        if (!availability.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("You are not authorized to delete this availability slot");
        }
        
        availabilityRepository.delete(availability);
    }
    
    @Transactional
    public Availability markAsUnavailable(Long availabilityId) {
        Availability availability = availabilityRepository.findById(availabilityId)
            .orElseThrow(() -> new RuntimeException("Availability slot not found with id: " + availabilityId));
        
        // Vérifier que le médecin connecté ne peut modifier que ses propres créneaux
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!availability.getDoctor().getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only modify your own availability slots");
        }
        
        availability.setIsAvailable(false);
        return availabilityRepository.save(availability);
    }
    
    @Transactional
    public Availability markAsAvailable(Long availabilityId) {
        Availability availability = availabilityRepository.findById(availabilityId)
            .orElseThrow(() -> new RuntimeException("Availability slot not found with id: " + availabilityId));
        
        // Vérifier que le médecin connecté ne peut modifier que ses propres créneaux
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!availability.getDoctor().getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only modify your own availability slots");
        }
        
        availability.setIsAvailable(true);
        return availabilityRepository.save(availability);
    }
    
    private AvailabilityDTO convertToDTO(Availability availability) {
        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setIdAvailability(availability.getIdAvailability());
        dto.setDoctorId(availability.getDoctor().getId());
        dto.setDoctorName(availability.getDoctor().getUserName());
        dto.setStartTime(availability.getStartTime());
        dto.setEndTime(availability.getEndTime());
        dto.setIsAvailable(availability.getIsAvailable());
        return dto;
    }
}
