package com.example.medicare.service;

import com.example.medicare.model.Appointment;
import com.example.medicare.model.Notification;
import com.example.medicare.model.User;
import com.example.medicare.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Transactional
    public Notification createNotification(User user, Appointment appointment, String message, String type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setAppointment(appointment);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public void notifyAppointmentCreated(Appointment appointment) {
        // Notification pour le médecin
        String doctorMessage = String.format("Nouveau rendez-vous avec %s le %s",
            appointment.getPatient().getUserName(),
            appointment.getAppointmentDate().toString());
        createNotification(appointment.getDoctor(), appointment, doctorMessage, "APPOINTMENT_CREATED");
        
        // Notification pour le patient
        String patientMessage = String.format("Votre rendez-vous avec Dr. %s a été créé pour le %s",
            appointment.getDoctor().getUserName(),
            appointment.getAppointmentDate().toString());
        createNotification(appointment.getPatient(), appointment, patientMessage, "APPOINTMENT_CREATED");
    }
    
    @Transactional
    public void notifyAppointmentModified(Appointment appointment) {
        // Notification pour le médecin
        String doctorMessage = String.format("Rendez-vous modifié avec %s - Nouveau statut: %s",
            appointment.getPatient().getUserName(),
            appointment.getStatus().toString());
        createNotification(appointment.getDoctor(), appointment, doctorMessage, "APPOINTMENT_MODIFIED");
        
        // Notification pour le patient
        String patientMessage = String.format("Votre rendez-vous avec Dr. %s a été modifié - Statut: %s",
            appointment.getDoctor().getUserName(),
            appointment.getStatus().toString());
        createNotification(appointment.getPatient(), appointment, patientMessage, "APPOINTMENT_MODIFIED");
    }
    
    @Transactional
    public void notifyAppointmentCancelled(Appointment appointment, User cancelledBy) {
        String cancelledByName = cancelledBy.getUserName();
        
        // Notification pour le médecin
        if (!appointment.getDoctor().getId().equals(cancelledBy.getId())) {
            String doctorMessage = String.format("Rendez-vous annulé par %s le %s",
                cancelledByName,
                appointment.getAppointmentDate().toString());
            createNotification(appointment.getDoctor(), appointment, doctorMessage, "APPOINTMENT_CANCELLED");
        }
        
        // Notification pour le patient
        if (!appointment.getPatient().getId().equals(cancelledBy.getId())) {
            String patientMessage = String.format("Votre rendez-vous avec Dr. %s a été annulé",
                appointment.getDoctor().getUserName());
            createNotification(appointment.getPatient(), appointment, patientMessage, "APPOINTMENT_CANCELLED");
        }
    }
    
    @Transactional
    public void notifyAppointmentConfirmed(Appointment appointment) {
        // Notification pour le patient uniquement
        String patientMessage = String.format("Votre rendez-vous avec Dr. %s le %s a été confirmé",
            appointment.getDoctor().getUserName(),
            appointment.getAppointmentDate().toString());
        createNotification(appointment.getPatient(), appointment, patientMessage, "APPOINTMENT_CONFIRMED");
    }
    
    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findUserNotificationsOrderedByDate(user);
    }
    
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findUnreadNotificationsByUser(user);
    }
    
    @Transactional(readOnly = true)
    public Long getUnreadNotificationCount(User user) {
        return notificationRepository.countByUserAndIsRead(user, false);
    }
    
    @Transactional
    public Notification markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        
        // Vérifier que la notification appartient bien à l'utilisateur
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to access this notification");
        }
        
        notification.setIsRead(true);
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> unreadNotifications = notificationRepository.findUnreadNotificationsByUser(user);
        unreadNotifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);
    }
    
    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        
        // Vérifier que la notification appartient bien à l'utilisateur
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to delete this notification");
        }
        
        notificationRepository.delete(notification);
    }
}
