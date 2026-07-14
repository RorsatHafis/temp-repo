package com.juwaicambodia.dto.response.inquiry;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpResponse {

    private Long id;
    private String notes;
    private LocalDate contactDate;
    private LocalDate nextFollowUpDate;
    private LocalDateTime createdAt;
    
}
