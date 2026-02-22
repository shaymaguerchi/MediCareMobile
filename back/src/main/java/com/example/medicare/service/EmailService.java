package com.example.medicare.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendResetCodeEmail(String email, String resetCode) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Code de réinitialisation de mot de passe - Medicare");
            message.setText("Votre code de réinitialisation est: " + resetCode + 
                          "Cordialement,\n" +
                          "L'équipe Medicare"
                          );
            
            mailSender.send(message);
            System.out.println("Reset code email sent to: " + email);
        } catch (Exception e) {
            System.err.println("Error sending reset code email: " + e.getMessage());
            throw new RuntimeException("Failed to send reset code email", e);
        }
    }
    
    public void sendPasswordResetSuccessEmail(String email) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Mot de passe réinitialisé avec succès - Medicare");
            message.setText("Bonjour,\n\n" +
                          "Votre mot de passe a été réinitialisé avec succès.\n\n" +
                          "Cordialement,\n" +
                          "L'équipe Medicare");
            
            mailSender.send(message);
            System.out.println("Password reset success email sent to: " + email);
        } catch (Exception e) {
            System.err.println("Error sending password reset success email: " + e.getMessage());
            throw new RuntimeException("Failed to send password reset success email", e);
        }
    }
}
