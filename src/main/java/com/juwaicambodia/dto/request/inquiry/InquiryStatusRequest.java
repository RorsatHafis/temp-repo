package com.juwaicambodia.dto.request.inquiry;

import com.juwaicambodia.enums.InquiryStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InquiryStatusRequest {

    @NotNull(message = "Status is required")
    private InquiryStatus status;
    
}
