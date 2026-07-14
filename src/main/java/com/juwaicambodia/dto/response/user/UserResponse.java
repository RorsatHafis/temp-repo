package com.juwaicambodia.dto.response.user;

import java.time.LocalDateTime;
import com.juwaicambodia.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class UserResponse {
    private Long id;
    private String email;
    private Role role;
    private String roleDisplay;
    private boolean active;
    private Long managedBranchId;
    private String managedBranchName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
