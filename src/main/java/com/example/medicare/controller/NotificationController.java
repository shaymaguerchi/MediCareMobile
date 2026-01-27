package com.example.medicare.controller;

import com.example.medicare.model.Notification;
import com.example.medicare.model.User;
import com.example.medicare.repository.UserRepository;
import com.example.medicare.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Management", description = "APIs for managing notifications")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {
    
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    
    @GetMapping("/me")
    @Operation(summary = "Get my notifications", description = "Retrieve all notifications for the current authenticated user")
    public ResponseEntity<List<Notification>> getMyNotifications() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        User user = userRepository.findByEmail(currentUserEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(notificationService.getUserNotifications(user));
    }
    
    @GetMapping("/me/unread")
    @Operation(summary = "Get my unread notifications", description = "Retrieve all unread notifications for the current authenticated user")
    public ResponseEntity<List<Notification>> getMyUnreadNotifications() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        User user = userRepository.findByEmail(currentUserEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(notificationService.getUnreadNotifications(user));
    }
    
    @GetMapping("/me/unread/count")
    @Operation(summary = "Get my unread notification count", description = "Get the count of unread notifications for the current authenticated user")
    public ResponseEntity<Long> getMyUnreadNotificationCount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        User user = userRepository.findByEmail(currentUserEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(notificationService.getUnreadNotificationCount(user));
    }
    
    @PutMapping("/me/mark-all-read")
    @Operation(summary = "Mark all my notifications as read", description = "Mark all notifications as read for the current authenticated user")
    public ResponseEntity<Void> markAllMyNotificationsAsRead() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        User user = userRepository.findByEmail(currentUserEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        notificationService.markAllAsRead(user);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user notifications", description = "Retrieve all notifications for a specific user")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Vérifier que l'utilisateur ne peut voir que ses propres notifications
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!user.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only view your own notifications");
        }
        
        return ResponseEntity.ok(notificationService.getUserNotifications(user));
    }
    
    @GetMapping("/user/{userId}/unread")
    @Operation(summary = "Get unread notifications", description = "Retrieve all unread notifications for a specific user")
    public ResponseEntity<List<Notification>> getUnreadNotifications(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Vérifier que l'utilisateur ne peut voir que ses propres notifications
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!user.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only view your own notifications");
        }
        
        return ResponseEntity.ok(notificationService.getUnreadNotifications(user));
    }
    
    @GetMapping("/user/{userId}/unread/count")
    @Operation(summary = "Get unread notification count", description = "Get the count of unread notifications for a specific user")
    public ResponseEntity<Long> getUnreadNotificationCount(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Vérifier que l'utilisateur ne peut voir que ses propres notifications
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!user.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only view your own notifications");
        }
        
        return ResponseEntity.ok(notificationService.getUnreadNotificationCount(user));
    }
    
    @PutMapping("/{notificationId}/mark-read")
    @Operation(summary = "Mark notification as read", description = "Mark a specific notification as read")
    public ResponseEntity<Notification> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(notificationService.markAsRead(notificationId, userId));
    }
    
    @PutMapping("/user/{userId}/mark-all-read")
    @Operation(summary = "Mark all notifications as read", description = "Mark all notifications as read for a specific user")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Vérifier que l'utilisateur ne peut modifier que ses propres notifications
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        if (!user.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("You can only modify your own notifications");
        }
        
        notificationService.markAllAsRead(user);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Delete notification", description = "Delete a specific notification")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        notificationService.deleteNotification(notificationId, userId);
        return ResponseEntity.noContent().build();
    }
}
