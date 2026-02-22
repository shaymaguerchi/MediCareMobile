package com.example.medicare.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.medicare.model.Appointment;
import com.example.medicare.model.Status;
import com.example.medicare.model.User;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByDoctor(User doctor);
    
    List<Appointment> findByPatient(User patient);
    
    List<Appointment> findByDoctorAndStatus(User doctor, Status status);
    
    List<Appointment> findByPatientAndStatus(User patient, Status status);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor AND a.status != 'CANCELLED' " +
           "AND a.appointmentDate = :appointmentDate")
    List<Appointment> findDoctorAppointmentsByDate(
        @Param("doctor") User doctor,
        @Param("appointmentDate") LocalDateTime appointmentDate
    );
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor " +
           "AND a.appointmentDate BETWEEN :startDate AND :endDate " +
           "ORDER BY a.appointmentDate")
    List<Appointment> findDoctorAppointmentsByDateRange(
        @Param("doctor") User doctor,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient " +
           "AND a.appointmentDate >= :fromDate " +
           "ORDER BY a.appointmentDate")
    List<Appointment> findUpcomingPatientAppointments(
        @Param("patient") User patient,
        @Param("fromDate") LocalDateTime fromDate
    );
    
    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor = :doctor")
    List<User> findPatientsByDoctor(@Param("doctor") User doctor);
    
    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor = :doctor AND a.status = :status")
    List<User> findPatientsByDoctorAndStatus(
        @Param("doctor") User doctor,
        @Param("status") Status status
    );

}
