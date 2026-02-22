package com.example.medicare.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.medicare.model.DoctorLeave;
import com.example.medicare.model.User;

@Repository
public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {
    
    List<DoctorLeave> findByDoctor(User doctor);
    
    @Query("SELECT dl FROM DoctorLeave dl WHERE dl.doctor = :doctor " +
           "AND dl.endDate >= :currentDate " +
           "ORDER BY dl.startDate")
    List<DoctorLeave> findUpcomingLeavesByDoctor(
        @Param("doctor") User doctor,
        @Param("currentDate") LocalDate currentDate
    );
    
    @Query("SELECT dl FROM DoctorLeave dl WHERE dl.doctor = :doctor " +
           "AND ((dl.startDate BETWEEN :startDate AND :endDate) OR " +
           "(dl.endDate BETWEEN :startDate AND :endDate) OR " +
           "(dl.startDate <= :startDate AND dl.endDate >= :endDate))")
    List<DoctorLeave> findOverlappingLeaves(
        @Param("doctor") User doctor,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT dl FROM DoctorLeave dl WHERE dl.doctor = :doctor " +
           "AND :date BETWEEN dl.startDate AND dl.endDate")
    List<DoctorLeave> findLeavesByDoctorAndDate(
        @Param("doctor") User doctor,
        @Param("date") LocalDate date
    );
}
