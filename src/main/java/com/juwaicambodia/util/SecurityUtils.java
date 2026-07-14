package com.juwaicambodia.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.juwaicambodia.security.CustomUserDetails;
import com.juwaicambodia.enums.Role;

public final class SecurityUtils {

    private SecurityUtils () {}

    public static Long getCurrentUserId () {

        CustomUserDetails userDetails = getCurrentUserDetails();
        return userDetails.getId();

    }

    public static CustomUserDetails getCurrentUserDetails () {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
 
        if (authentication == null || !authentication.isAuthenticated()) {

            throw new IllegalStateException(
                    "No authenticated user found in SecurityContext. " +
                    "This method must only be called within an authenticated request."
            );
            
        }
 
        return (CustomUserDetails) authentication.getPrincipal();

    }

    public static Role getCurrentRole() {
        String authority = getCurrentUserDetails().getAuthorities().iterator().next().getAuthority();
        return Role.valueOf(authority.replace("ROLE_", ""));
    }
    
}
