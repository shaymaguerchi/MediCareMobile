package com.example.medicare.service;

import com.example.medicare.DTO.DoctorLeaveDTO;
import com.example.medicare.model.DoctorLeave;
import com.example.medicare.model.User;
import com.example.medicare.repository.DoctorLeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorLeaveService {
    
    private final DoctorLeaveRepository doctorLeaveRepository;
    private final DoctorService doctorService;
    
    @Transactional(readOnly = true)
    public List<DoctorLeaveDTO> getDoctorLeaves(Long doctorId) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté consulte ses propres congés
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only view your own leaves");
        }
        
        List<DoctorLeave> leaves = doctorLeaveRepository.findByDoctor(doctor);
        return leaves.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<DoctorLeaveDTO> getUpcomingLeaves(Long doctorId) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté consulte ses propres congés
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only view your own leaves");
        }
        
        List<DoctorLeave> leaves = doctorLeaveRepository.findUpcomingLeavesByDoctor(doctor, LocalDate.now());
        return leaves.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public DoctorLeave createLeave(Long doctorId, DoctorLeaveDTO leaveDTO) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté ne peut créer que ses propres congés
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only create leaves for yourself");
        }
        
        // Validation: startDate doit être avant ou égal à endDate
        if (leaveDTO.getStartDate().isAfter(leaveDTO.getEndDate())) {
            throw new RuntimeException("Start date must be before or equal to end date");
        }
        
        // Validation: vérifier les chevauchements
        List<DoctorLeave> overlapping = doctorLeaveRepository.findOverlappingLeaves(
            doctor, 
            leaveDTO.getStartDate(), 
            leaveDTO.getEndDate()
        );
        if (!overlapping.isEmpty()) {
            throw new RuntimeException("Leave period overlaps with existing leave");
        }
        
        DoctorLeave leave = new DoctorLeave();
        leave.setDoctor(doctor);
        leave.setStartDate(leaveDTO.getStartDate());
        leave.setEndDate(leaveDTO.getEndDate());
        
        return doctorLeaveRepository.save(leave);
    }
    
    @Transactional
    public void deleteLeave(Long leaveId, Long doctorId) {
        DoctorLeave leave = doctorLeaveRepository.findById(leaveId)
            .orElseThrow(() -> new RuntimeException("Leave not found with id: " + leaveId));
        
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que le médecin connecté ne peut supprimer que ses propres congés
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!doctor.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only delete your own leaves");
        }
        
        // Vérifier que le congé appartient bien au médecin
        if (!leave.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("You are not authorized to delete this leave");
        }
        
        doctorLeaveRepository.delete(leave);
    }
    
    @Transactional(readOnly = true)
    public boolean isDoctorOnLeave(Long doctorId, LocalDate date) {
        User doctor = doctorService.getDoctorById(doctorId);
        List<DoctorLeave> leaves = doctorLeaveRepository.findLeavesByDoctorAndDate(doctor, date);
        return !leaves.isEmpty();
    }
    
    private DoctorLeaveDTO convertToDTO(DoctorLeave leave) {
        DoctorLeaveDTO dto = new DoctorLeaveDTO();
        dto.setIdLeave(leave.getIdLeave());
        dto.setDoctorId(leave.getDoctor().getId());
        dto.setDoctorName(leave.getDoctor().getUserName());
        dto.setStartDate(leave.getStartDate());
        dto.setEndDate(leave.getEndDate());
        return dto;
    }
}
