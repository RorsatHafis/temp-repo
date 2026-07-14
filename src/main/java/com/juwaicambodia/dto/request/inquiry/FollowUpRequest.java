package com.juwaicambodia.dto.request.inquiry;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpRequest {

    @NotBlank(message = "Follow-up notes are required")
    @Size(max = 5000, message = "Notes must not exceed 5000 characters")
    private String notes;
 
    /** When the contact actually happened. Null = today (set by service). */
    private LocalDate contactDate;
 
    /** When the agent plans to follow up next. */
    private LocalDate nextFollowUpDate;
    
}
