package com.juwaicambodia.config;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.juwaicambodia.security.CustomUserDetails;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<Long> auditorProvider () {

        return () -> {

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();
 
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication.getPrincipal().equals("anonymousUser")) {

                return Optional.empty();

            }
 
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            return Optional.of(userDetails.getId());

        };
        
    }
    
}
