package com.example.medicare.repository;

import com.example.medicare.model.Role;
import com.example.medicare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    
    List<User> findByRole(Role role);
    
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' AND u.specialty = :specialty")
    List<User> findDoctorsBySpecialty(@Param("specialty") String specialty);
    
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' " +
           "AND (LOWER(u.userName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.specialty) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<User> searchDoctors(@Param("search") String search);
    
    @Query("SELECT DISTINCT u.specialty FROM User u WHERE u.role = 'DOCTOR' AND u.specialty IS NOT NULL")
    List<String> findAllSpecialties();
}
