package com.juwaicambodia.dto.request.user;

import com.juwaicambodia.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 8, max = 100) private String password;
    @NotNull private Role role;
    @Positive private Long managedBranchId;
}
