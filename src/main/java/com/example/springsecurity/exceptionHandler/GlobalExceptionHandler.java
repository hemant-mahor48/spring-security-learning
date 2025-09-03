package com.example.springsecurity.exceptionHandler;

import com.example.springsecurity.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global exception handler that works with your existing code
 * Catches RuntimeExceptions and other exceptions from your current controllers/services
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle all RuntimeExceptions from your existing services
     * This catches the RuntimeExceptions you're already throwing
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.error("Runtime exception [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI(), ex);

        // Determine appropriate status code based on exception message
        HttpStatus status = determineStatusFromMessage(ex.getMessage());
        String userFriendlyMessage = makeMessageUserFriendly(ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                userFriendlyMessage,
                request.getRequestURI(),
                traceId
        );

        return new ResponseEntity<>(errorResponse, status);
    }

    /**
     * Handle Spring Security Authentication exceptions
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Authentication error [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = ErrorResponse.unauthorized(
                "Authentication failed: " + ex.getMessage(), request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle Spring Security Access Denied exceptions
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Access denied [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = ErrorResponse.forbidden(
                "Access denied: " + ex.getMessage(), request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * Handle validation errors (if you add @Valid in future)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Validation error [{}] at {}", traceId, request.getRequestURI());

        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = ErrorResponse.badRequest(
                "Validation failed", request.getRequestURI());
        errorResponse.setTraceId(traceId);
        errorResponse.setDetails(Map.of("validationErrors", validationErrors));

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle method argument type mismatch (e.g., string instead of number)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Type mismatch error [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI());

        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
                ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());

        ErrorResponse errorResponse = ErrorResponse.badRequest(message, request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle database constraint violations
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.error("Data integrity violation [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI());

        String message = "Data integrity violation";
        if (ex.getMessage().toLowerCase().contains("unique")) {
            message = "A record with the same value already exists";
        } else if (ex.getMessage().toLowerCase().contains("foreign key")) {
            message = "Cannot delete record due to existing references";
        }

        ErrorResponse errorResponse = ErrorResponse.badRequest(message, request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Illegal argument [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = ErrorResponse.badRequest(ex.getMessage(), request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString();
        log.error("Unexpected exception [{}]: {} at {}", traceId, ex.getMessage(), request.getRequestURI(), ex);

        ErrorResponse errorResponse = ErrorResponse.internalServerError(
                "An internal server error occurred", request.getRequestURI());
        errorResponse.setTraceId(traceId);

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Determine HTTP status from exception message (works with your existing RuntimeExceptions)
     */
    private HttpStatus determineStatusFromMessage(String message) {
        if (message == null) return HttpStatus.INTERNAL_SERVER_ERROR;

        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("not found") || lowerMessage.contains("does not exist")) {
            return HttpStatus.NOT_FOUND;
        } else if (lowerMessage.contains("already exists") || lowerMessage.contains("duplicate")) {
            return HttpStatus.BAD_REQUEST;
        } else if (lowerMessage.contains("invalid") || lowerMessage.contains("illegal")) {
            return HttpStatus.BAD_REQUEST;
        } else if (lowerMessage.contains("unauthorized") || lowerMessage.contains("authentication")) {
            return HttpStatus.UNAUTHORIZED;
        } else if (lowerMessage.contains("forbidden") || lowerMessage.contains("access denied")) {
            return HttpStatus.FORBIDDEN;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    /**
     * Make exception messages more user-friendly
     */
    private String makeMessageUserFriendly(String message) {
        if (message == null) return "An error occurred";

        // Keep the original message but ensure it's user-friendly
        if (message.toLowerCase().contains("runtime exception")) {
            return message.replace("RuntimeException: ", "").replace("java.lang.RuntimeException: ", "");
        }

        return message;
    }
}
