package com.juwaicambodia.security;
 
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
 
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
 
/**
 * Fires when a request hits a protected endpoint with NO valid authentication
 * at all (no token, expired token, malformed token). This is the true "401"
 * case: the server doesn't know who you are.
 *
 * Without this bean registered, Spring Security falls back to its default
 * Http403ForbiddenEntryPoint, which returns a bare 403 with an empty body --
 * that's the mismatch we were seeing in testing.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
 
    private final ObjectMapper objectMapper;
 
    public JwtAuthenticationEntryPoint (ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;

    }
 
    @Override
    public void commence (HttpServletRequest request, HttpServletResponse response,
                          AuthenticationException authException) throws IOException {
 
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
 
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("message", "Authentication required. Please log in.");
        body.put("path", request.getRequestURI());
        body.put("timestamp", LocalDateTime.now());
 
        objectMapper.writeValue(response.getWriter(), body);
        
    }
}
 