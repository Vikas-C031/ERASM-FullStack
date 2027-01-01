package com.erasm.exception;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        ErrorResponse body = new ErrorResponse();
        body.setTimestamp(LocalDateTime.now());
        body.setStatus(status.value());
        body.setError(status.getReasonPhrase());
        body.setMessage(message);
        if (status.is4xxClientError()) logger.warn("Request rejected with status {}", status.value());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler({UserNotFoundException.class, EmployeeNotFoundException.class, RoleNotFoundException.class,
            ProjectNotFoundException.class, ResourceRequestNotFoundException.class, SkillNotFoundException.class,
            jakarta.persistence.EntityNotFoundException.class})
    ResponseEntity<ErrorResponse> missing(Exception ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErrorResponse> missingRoute() {
        return error(HttpStatus.NOT_FOUND, "Page not found.");
    }

    @ExceptionHandler(RegistrationConflictException.class)
    ResponseEntity<ErrorResponse> conflict(RegistrationConflictException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, AllocationException.class})
    ResponseEntity<ErrorResponse> invalid(RuntimeException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
        var field = ex.getBindingResult().getFieldError();
        return error(HttpStatus.BAD_REQUEST, field == null ? "Invalid input."
                : field.getField() + " — " + field.getDefaultMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, ServletRequestBindingException.class,
            MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorResponse> malformed() {
        return error(HttpStatus.BAD_REQUEST, "Check the required fields, dates, numbers and selected values.");
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorResponse> unauthorized() {
        return error(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErrorResponse> forbidden() {
        return error(HttpStatus.FORBIDDEN, "You do not have permission for this action.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> integrity() {
        logger.warn("Database write rejected by a constraint");
        return error(HttpStatus.CONFLICT, "A unique value is already used or another record depends on this one.");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    ResponseEntity<ErrorResponse> concurrentChange() {
        return error(HttpStatus.CONFLICT, "Another edit is in progress. Refresh and retry.");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception ex) {
        logger.error("Unexpected failure in request processing ({})", ex.getClass().getSimpleName());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
    }
}
