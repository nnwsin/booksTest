package com.example.demo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// @ControllerAdvice tells Spring:
// "Apply these exception handlers globally across all controllers"
@ControllerAdvice
public class GlobalExceptionHandler {

    // -----------------------------
    // 1. Handle Resource Not Found (404)
    // -----------------------------
    @ExceptionHandler(ResourceNotFoundException.class) // this method will run when ResourceNotFoundException is thrown
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        // Build custom error response object
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),         // current time when error happened
                ex.getMessage(),             // exception message (e.g. "Book not found with id 5")
                request.getRequestURI(),     // the API endpoint path that caused the error
                "NOT_FOUND"                  // custom error code for easy debugging
        );

        // Return error response with HTTP status 404
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    // -----------------------------
    // 2. Handle Validation Errors (400)
    // -----------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class) // runs when @Valid fails on a request body
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        // Collect all field validation errors into a map: { field -> error message }
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(err -> {
            String field = ((FieldError) err).getField();  // field name (e.g. "title")
            String msg = err.getDefaultMessage();         // validation message (e.g. "Title is required")
            errors.put(field, msg);
        });

        // Build ErrorResponse object
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),          // timestamp
                "Validation failed",          // generic message
                errors.toString(),            // details: convert map of errors to a string
                "VALIDATION_ERROR"            // custom error code
        );

        // Return 400 Bad Request with error body
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // -----------------------------
    // 3. Handle All Other Exceptions (500)
    // -----------------------------
    @ExceptionHandler(Exception.class) // fallback for any exception not handled above
    public ResponseEntity<ErrorResponse> handleOther(Exception ex, HttpServletRequest request) {
        // Build response with generic details
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),          // when error happened
                ex.getMessage(),              // the exception message (be careful: may leak internal info in prod)
                request.getRequestURI(),      // API path
                "INTERNAL_ERROR"              // generic error code
        );

        // Return 500 Internal Server Error
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
