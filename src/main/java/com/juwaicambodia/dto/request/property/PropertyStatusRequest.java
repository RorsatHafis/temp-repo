package com.juwaicambodia.dto.request.property;

import com.juwaicambodia.enums.PropertyStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PropertyStatusRequest {

    @NotNull(message = "Status is required")
    private PropertyStatus status;
}
