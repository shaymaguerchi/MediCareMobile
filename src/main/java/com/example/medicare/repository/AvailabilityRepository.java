package com.example.medicare.repository;

import com.example.medicare.model.Availability;
import com.example.medicare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    
    List<Availability> findByDoctor(User doctor);
    
    List<Availability> findByDoctorAndIsAvailable(User doctor, Boolean isAvailable);
    
    @Query("SELECT a FROM Availability a WHERE a.doctor = :doctor " +
           "AND a.isAvailable = true " +
           "AND a.startTime >= :fromDate " +
           "ORDER BY a.startTime")
    List<Availability> findAvailableSlotsByDoctor(
        @Param("doctor") User doctor,
        @Param("fromDate") LocalDateTime fromDate
    );
    
    @Query("SELECT a FROM Availability a WHERE a.doctor = :doctor " +
           "AND ((a.startTime BETWEEN :startTime AND :endTime) OR " +
           "(a.endTime BETWEEN :startTime AND :endTime) OR " +
           "(a.startTime <= :startTime AND a.endTime >= :endTime))")
    List<Availability> findOverlappingAvailabilities(
        @Param("doctor") User doctor,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT a FROM Availability a WHERE a.doctor = :doctor " +
           "AND a.startTime BETWEEN :startDate AND :endDate " +
           "AND a.isAvailable = true " +
           "ORDER BY a.startTime")
    List<Availability> findDoctorAvailabilityByDateRange(
        @Param("doctor") User doctor,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
