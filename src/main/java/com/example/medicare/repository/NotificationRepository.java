package com.example.medicare.repository;

import com.example.medicare.model.Appointment;
import com.example.medicare.model.Notification;
import com.example.medicare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUser(User user);
    
    List<Notification> findByUserAndIsRead(User user, Boolean isRead);
    
    List<Notification> findByAppointment(Appointment appointment);
    
    @Query("SELECT n FROM Notification n WHERE n.user = :user " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findUserNotificationsOrderedByDate(@Param("user") User user);
    
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotificationsByUser(@Param("user") User user);
    
    Long countByUserAndIsRead(User user, Boolean isRead);
}
