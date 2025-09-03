package com.example.springsecurity.exceptionHandler;

import com.example.springsecurity.error.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Custom Authentication Entry Point that works with your existing security setup
 * Handles unauthenticated access attempts with structured JSON responses
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        String traceId = UUID.randomUUID().toString();
        String path = request.getRequestURI();

        log.warn("Authentication failed [{}]: {} for path: {}",
                traceId, authException.getMessage(), path);

        // Create error response
        ErrorResponse errorResponse = ErrorResponse.unauthorized(
                determineErrorMessage(authException), path);
        errorResponse.setTraceId(traceId);

        // Set response headers
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Add WWW-Authenticate header for proper HTTP authentication
        response.setHeader("WWW-Authenticate", "Bearer realm=\"Application\"");

        // Add security headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate");

        // Write JSON response
        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }

    /**
     * Determine user-friendly error message based on exception type
     */
    private String determineErrorMessage(AuthenticationException authException) {
        String exceptionName = authException.getClass().getSimpleName();

        switch (exceptionName) {
            case "BadCredentialsException":
                return "Invalid authentication credentials";

            case "InsufficientAuthenticationException":
                return "Authentication is required to access this resource";

            case "AccountExpiredException":
                return "Account has expired";

            case "LockedException":
                return "Account is locked";

            case "DisabledException":
                return "Account is disabled";

            case "CredentialsExpiredException":
                return "Credentials have expired";

            default:
                return "Authentication is required to access this resource";
        }
    }
}
