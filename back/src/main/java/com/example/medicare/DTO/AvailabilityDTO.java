package com.example.medicare.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class AvailabilityDTO {
    
    private Long idAvailability;
    
    private Long doctorId;
    
    private String doctorName;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Boolean isAvailable;
}
