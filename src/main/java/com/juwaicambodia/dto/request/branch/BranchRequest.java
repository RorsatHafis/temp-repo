package com.juwaicambodia.dto.request.branch;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BranchRequest {
    @NotBlank @Size(max = 150) private String name;
    @NotBlank @Size(max = 30) private String code;
    @Positive private Long provinceId;
    @Size(max = 100) private String district;
    @Size(max = 500) private String address;
    private Boolean active;
}
