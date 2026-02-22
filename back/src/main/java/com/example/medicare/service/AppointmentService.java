package com.example.medicare.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicare.DTO.CreateAppointmentRequest;
import com.example.medicare.model.Appointment;
import com.example.medicare.model.Role;
import com.example.medicare.model.Status;
import com.example.medicare.model.User;
import com.example.medicare.repository.AppointmentRepository;
import com.example.medicare.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getDoctorAppointments(Long doctorId) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que l'utilisateur connecté est bien le médecin concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(doctorId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findByDoctor(doctor);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getPatientAppointments(Long patientId) {
        User patient = patientService.getPatientById(patientId);
        
        // Vérifier que l'utilisateur connecté est soit le patient soit un médecin
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() == Role.PATIENT && !currentUser.getId().equals(patientId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findByPatient(patient);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getCurrentUserAppointments(String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() == Role.PATIENT) {
            return appointmentRepository.findByPatient(currentUser);
        } else if (currentUser.getRole() == Role.DOCTOR) {
            return appointmentRepository.findByDoctor(currentUser);
        } else {
            throw new RuntimeException("Invalid user role for appointments");
        }
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getDoctorAppointmentsByStatus(Long doctorId, Status status) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que l'utilisateur connecté est bien le médecin concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(doctorId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findByDoctorAndStatus(doctor, status);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getPatientAppointmentsByStatus(Long patientId, Status status) {
        User patient = patientService.getPatientById(patientId);
        
        // Vérifier que l'utilisateur connecté est bien le patient concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(patientId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findByPatientAndStatus(patient, status);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getDoctorAppointmentsByDateRange(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        User doctor = doctorService.getDoctorById(doctorId);
        
        // Vérifier que l'utilisateur connecté est bien le médecin concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(doctorId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findDoctorAppointmentsByDateRange(doctor, startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> getUpcomingPatientAppointments(Long patientId) {
        User patient = patientService.getPatientById(patientId);
        
        // Vérifier que l'utilisateur connecté est bien le patient concerné
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (!currentUser.getId().equals(patientId)) {
            throw new RuntimeException("You can only view your own appointments");
        }
        
        return appointmentRepository.findUpcomingPatientAppointments(patient, LocalDateTime.now());
    }
    
    @Transactional
    public Appointment createAppointment(Long doctorId, Long patientId, LocalDateTime appointmentDate) {
        try {
            System.out.println("=== CREATE APPOINTMENT CORE DEBUG ===");
            System.out.println("Doctor ID: " + doctorId);
            System.out.println("Patient ID: " + patientId);
            System.out.println("Appointment Date: " + appointmentDate);
            
            System.out.println("Getting doctor by ID...");
            User doctor = doctorService.getDoctorById(doctorId);
            System.out.println("Doctor found: " + doctor.getUserName());
            
            System.out.println("Getting patient by ID...");
            User patient = patientService.getPatientById(patientId);
            System.out.println("Patient found: " + patient.getUserName());
            
            // Validation: la date ne peut pas être dans le passé
            System.out.println("Validating appointment date...");
            if (appointmentDate.isBefore(LocalDateTime.now())) {
                System.err.println("ERROR: Appointment date is in the past");
                throw new RuntimeException("Appointment date cannot be in the past");
            }
            System.out.println("Date validation passed");
            
            // Vérifier si le médecin a déjà un rendez-vous à cette date
            System.out.println("Checking for existing appointments...");
            List<Appointment> existingAppointments = appointmentRepository.findDoctorAppointmentsByDate(doctor, appointmentDate);
            System.out.println("Found " + existingAppointments.size() + " existing appointments");
            
            if (!existingAppointments.isEmpty()) {
                System.err.println("ERROR: Doctor already has appointment at this time");
                throw new RuntimeException("Doctor already has an appointment at this time");
            }
            
            System.out.println("Creating appointment object...");
            Appointment appointment = new Appointment();
            appointment.setDoctor(doctor);
            appointment.setPatient(patient);
            appointment.setAppointmentDate(appointmentDate);
            appointment.setStatus(Status.PENDING);
            
            System.out.println("Saving appointment to database...");
            Appointment savedAppointment = appointmentRepository.save(appointment);
            System.out.println("Appointment saved with ID: " + savedAppointment.getIdAppointment());
            
            // Envoyer les notifications
            System.out.println("Sending notifications...");
            notificationService.notifyAppointmentCreated(savedAppointment);
            System.out.println("Notifications sent");
            
            System.out.println("=== END CREATE APPOINTMENT CORE DEBUG ===");
            return savedAppointment;
        } catch (Exception e) {
            System.err.println("=== CREATE APPOINTMENT CORE ERROR ===");
            System.err.println("Error in createAppointment: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END CREATE APPOINTMENT CORE ERROR ===");
            throw e;
        }
    }
    
    @Transactional
    public Appointment createAppointmentForCurrentUser(CreateAppointmentRequest request, String email) {
        try {
            System.out.println("=== CREATE APPOINTMENT SERVICE DEBUG ===");
            System.out.println("Email: " + email);
            System.out.println("Request: " + request);
            
            System.out.println("Finding user by email...");
            User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
            
            System.out.println("User found: " + currentUser.getUserName());
            System.out.println("User ID: " + currentUser.getId());
            System.out.println("User role: " + currentUser.getRole());
            
            if (currentUser.getRole() != Role.PATIENT) {
                System.err.println("ERROR: User is not a PATIENT, role is: " + currentUser.getRole());
                throw new RuntimeException("Only patients can create appointments");
            }
            
            System.out.println("User is PATIENT, proceeding to create appointment...");
            System.out.println("Doctor ID: " + request.getDoctorId());
            System.out.println("Patient ID: " + currentUser.getId());
            System.out.println("Appointment Date: " + request.getAppointmentDate());
            
            Appointment result = createAppointment(request.getDoctorId(), currentUser.getId(), request.getAppointmentDate());
            
            System.out.println("Appointment created with ID: " + result.getIdAppointment());
            System.out.println("=== END CREATE APPOINTMENT SERVICE DEBUG ===");
            
            return result;
        } catch (Exception e) {
            System.err.println("=== CREATE APPOINTMENT SERVICE ERROR ===");
            System.err.println("Error in createAppointmentForCurrentUser: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END CREATE APPOINTMENT SERVICE ERROR ===");
            throw e;
        }
    }
    
    @Transactional
    public Appointment updateAppointmentDate(Long appointmentId, LocalDateTime newDate, Long userId) {
        Appointment appointment = getAppointmentById(appointmentId);
        
        // Vérifier que l'utilisateur est soit le patient soit le médecin
        if (!appointment.getDoctor().getId().equals(userId) && !appointment.getPatient().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to modify this appointment");
        }
        
        // Validation: la nouvelle date ne peut pas être dans le passé
        if (newDate.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Appointment date cannot be in the past");
        }
        
        // Vérifier si le médecin a déjà un rendez-vous à cette nouvelle date
        List<Appointment> existingAppointments = appointmentRepository.findDoctorAppointmentsByDate(appointment.getDoctor(), newDate);
        for (Appointment existing : existingAppointments) {
            if (!existing.getIdAppointment().equals(appointmentId)) {
                throw new RuntimeException("Doctor already has an appointment at this time");
            }
        }
        
        appointment.setAppointmentDate(newDate);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        // Envoyer les notifications
        notificationService.notifyAppointmentModified(updatedAppointment);
        
        return updatedAppointment;
    }
    
    @Transactional
    public Appointment updateAppointmentDateForCurrentUser(Long appointmentId, LocalDateTime newDate, String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        return updateAppointmentDate(appointmentId, newDate, currentUser.getId());
    }
    
    @Transactional
    public Appointment confirmAppointment(Long appointmentId, Long doctorId) {
        Appointment appointment = getAppointmentById(appointmentId);
        
        // Vérifier que c'est bien le médecin qui confirme
        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("Only the doctor can confirm this appointment");
        }
        
        if (appointment.getStatus() == Status.CANCELLED) {
            throw new RuntimeException("Cannot confirm a cancelled appointment");
        }
        
        appointment.setStatus(Status.CONFIRMED);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        // Envoyer les notifications
        notificationService.notifyAppointmentConfirmed(updatedAppointment);
        
        return updatedAppointment;
    }
    
    @Transactional
    public Appointment confirmAppointmentForCurrentUser(Long appointmentId, String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Only doctors can confirm appointments");
        }
        
        return confirmAppointment(appointmentId, currentUser.getId());
    }
    
    @Transactional
    public Appointment rejectAppointmentForCurrentUser(Long appointmentId, String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        if (currentUser.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Only doctors can reject appointments");
        }
        
        Appointment appointment = getAppointmentById(appointmentId);
        
        // Vérifier que c'est bien le médecin qui rejette
        if (!appointment.getDoctor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the doctor can reject this appointment");
        }
        
        if (appointment.getStatus() == Status.CANCELLED) {
            throw new RuntimeException("Cannot reject a cancelled appointment");
        }
        
        appointment.setStatus(Status.CANCELLED);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        // Envoyer les notifications
        notificationService.notifyAppointmentCancelled(updatedAppointment, currentUser);
        
        return updatedAppointment;
    }
    
    @Transactional
    public Appointment cancelAppointment(Long appointmentId, Long userId) {
        Appointment appointment = getAppointmentById(appointmentId);
        
        // Vérifier que l'utilisateur est soit le patient soit le médecin
        if (!appointment.getDoctor().getId().equals(userId) && !appointment.getPatient().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to cancel this appointment");
        }
        
        if (appointment.getStatus() == Status.CANCELLED) {
            throw new RuntimeException("Appointment is already cancelled");
        }
        
        User cancelledBy = (appointment.getDoctor().getId().equals(userId)) 
            ? appointment.getDoctor() 
            : appointment.getPatient();
        
        appointment.setStatus(Status.CANCELLED);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        // Envoyer les notifications
        notificationService.notifyAppointmentCancelled(updatedAppointment, cancelledBy);
        
        return updatedAppointment;
    }
    
    @Transactional
    public Appointment cancelAppointmentForCurrentUser(Long appointmentId, String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        return cancelAppointment(appointmentId, currentUser.getId());
    }
    
    @Transactional
    public void deleteAppointment(Long appointmentId, Long userId) {
        Appointment appointment = getAppointmentById(appointmentId);
        
        // Vérifier que l'utilisateur est soit le patient soit le médecin
        if (!appointment.getDoctor().getId().equals(userId) && !appointment.getPatient().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to delete this appointment");
        }
        
        appointmentRepository.delete(appointment);
    }
    
    @Transactional
    public void deleteAppointmentForCurrentUser(Long appointmentId, String email) {
        User currentUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        deleteAppointment(appointmentId, currentUser.getId());
    }
}