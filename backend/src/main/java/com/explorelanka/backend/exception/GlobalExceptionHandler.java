package com.explorelanka.backend.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<?> error(int code, String message) {
        return ResponseEntity.status(code).body(Map.of("message", message));
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> missing(ResourceNotFoundException e) {
        return error(404, e.getMessage());
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalid(IllegalArgumentException e) {
        return error(400, e.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        return error(400,
                e.getBindingResult().getFieldErrors().stream().map(f -> f.getField() + ": " + f.getDefaultMessage())
                        .distinct().collect(java.util.stream.Collectors.joining("; ")));
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> auth() {
        return error(401, "Invalid email or password");
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> denied() {
        return error(403, "You do not have permission for this action");
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflict() {
        return error(409,
                "This record is duplicated or referenced by another record. Remove dependent records first, or mark it unavailable.");
    }
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<?> stale() {
        return error(409, "This record changed. Refresh and try again.");
    }
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed() {
        return error(400, "Invalid request. Check dates and numeric fields.");
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<?> large() {
        return error(413, "Images must be smaller than 5 MB");
    }
}
