package com.juwaicambodia.dto.request.user;

import com.juwaicambodia.enums.Role;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UserAdminUpdateRequest {
    private Role role;
    private Boolean active;
    @Positive private Long managedBranchId;
}
