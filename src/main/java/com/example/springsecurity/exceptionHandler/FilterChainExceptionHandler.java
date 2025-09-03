package com.example.springsecurity.exceptionHandler;

import com.example.springsecurity.error.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter to handle exceptions that occur in your existing JWT filter and security chain
 * Works with your current JwtFilter without requiring changes
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FilterChainExceptionHandler extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (Exception exception) {
            log.error("Exception caught in FilterChainExceptionHandler: {}", exception.getMessage(), exception);
            handleFilterChainException(request, response, exception);
        }
    }

    /**
     * Handle exceptions that occur in your existing filters
     */
    private void handleFilterChainException(HttpServletRequest request,
                                            HttpServletResponse response,
                                            Exception exception) throws IOException {

        String traceId = UUID.randomUUID().toString();
        String path = request.getRequestURI();

        log.error("Filter chain exception [{}]: {} at {}", traceId, exception.getMessage(), path, exception);

        ErrorResponse errorResponse = createErrorResponse(exception, path, traceId);

        // Set response status and headers
        response.setStatus(errorResponse.getStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Add security headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate");

        // Write JSON response
        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }

    /**
     * Create appropriate error response based on exception type
     * Works with any exceptions thrown by your existing JWT filter
     */
    private ErrorResponse createErrorResponse(Exception exception, String path, String traceId) {

        // Handle Spring Security authentication exceptions
        if (exception instanceof org.springframework.security.core.AuthenticationException) {
            ErrorResponse errorResponse = ErrorResponse.unauthorized(
                    "Authentication failed: " + exception.getMessage(), path);
            errorResponse.setTraceId(traceId);
            return errorResponse;
        }

        // Handle Spring Security access denied exceptions
        if (exception instanceof org.springframework.security.access.AccessDeniedException) {
            ErrorResponse errorResponse = ErrorResponse.forbidden(
                    "Access denied: " + exception.getMessage(), path);
            errorResponse.setTraceId(traceId);
            return errorResponse;
        }

        // Handle JWT library exceptions (from your existing JWT processing)
        String exceptionName = exception.getClass().getSimpleName();
        switch (exceptionName) {
            case "ExpiredJwtException":
                ErrorResponse expiredResponse = ErrorResponse.unauthorized("JWT token has expired", path);
                expiredResponse.setTraceId(traceId);
                return expiredResponse;

            case "MalformedJwtException":
                ErrorResponse malformedResponse = ErrorResponse.unauthorized("JWT token is malformed", path);
                malformedResponse.setTraceId(traceId);
                return malformedResponse;

            case "SignatureException":
                ErrorResponse signatureResponse = ErrorResponse.unauthorized("JWT token signature is invalid", path);
                signatureResponse.setTraceId(traceId);
                return signatureResponse;

            case "UnsupportedJwtException":
                ErrorResponse unsupportedResponse = ErrorResponse.unauthorized("JWT token format is not supported", path);
                unsupportedResponse.setTraceId(traceId);
                return unsupportedResponse;

            case "IllegalArgumentException":
                if (exception.getMessage().toLowerCase().contains("jwt")) {
                    ErrorResponse jwtResponse = ErrorResponse.unauthorized("Invalid JWT token", path);
                    jwtResponse.setTraceId(traceId);
                    return jwtResponse;
                }
                break;
        }

        // Handle RuntimeExceptions from your existing code
        if (exception instanceof RuntimeException) {
            String message = exception.getMessage();
            if (message != null && message.toLowerCase().contains("not found")) {
                ErrorResponse notFoundResponse = ErrorResponse.notFound(message, path);
                notFoundResponse.setTraceId(traceId);
                return notFoundResponse;
            } else if (message != null && message.toLowerCase().contains("already exists")) {
                ErrorResponse badRequestResponse = ErrorResponse.badRequest(message, path);
                badRequestResponse.setTraceId(traceId);
                return badRequestResponse;
            }
        }

        // Generic server error
        ErrorResponse genericResponse = ErrorResponse.internalServerError(
                "An internal security error occurred", path);
        genericResponse.setTraceId(traceId);
        return genericResponse;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // This filter should run for all requests to catch any filter exceptions
        return false;
    }
}
