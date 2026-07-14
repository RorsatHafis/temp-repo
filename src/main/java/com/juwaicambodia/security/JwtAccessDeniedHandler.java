package com.juwaicambodia.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
 
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
 
/**
 * Fires when a request IS authenticated (valid token) but the caller's role
 * doesn't satisfy the endpoint's authorization rule -- e.g. a plain AGENT
 * hitting an ADMIN/BRANCH_MANAGER-only endpoint. This is the true "403" case:
 * the server knows exactly who you are, and the answer is still no.
 *
 * Without this bean, Spring Security's default behavior returns a bare 403
 * with an empty body -- functionally correct, but inconsistent with the rest
 * of this API's error response shape (see GlobalExceptionHandler).
 */

@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
 
    private final ObjectMapper objectMapper;
 
    public JwtAccessDeniedHandler(ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;

    }
 
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException {
 
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
 
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("message", "You do not have permission to perform this action.");
        body.put("path", request.getRequestURI());
        body.put("timestamp", LocalDateTime.now());
 
        objectMapper.writeValue(response.getWriter(), body);

    }
}
 