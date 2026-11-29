package com.chaukas.exception;

import com.chaukas.exception.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.*;

import static com.chaukas.constants.ErrorCode.*;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> userAlreadyExistsExceptionHandler(UserAlreadyExistsException exception) {
        log.error(exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(exception.getMessage(),
                                USER_ALREADY_EXISTS.name(),
                                Instant.now(),
                                null
                        )
                );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> badCredentialsException(BadCredentialsException exception) {
        log.error(exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Invalid Username or Password",
                                "Unauthorized",
                                Instant.now(),
                                null
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException exception) {
        Map<String, List<String>> details = new HashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(e -> {
                            if (!details.containsKey(e.getField())) {
                                details.put(e.getField(), new ArrayList<>());
                            }
                            details.get(e.getField()).add(e.getDefaultMessage());
                        }
                );
        log.error("Validation failed", exception);
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("Validation failed",
                                VALIDATION_FAILED.name(),
                                Instant.now(),
                                details
                        )
                );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> authenticationExceptionHandler(AuthenticationException exception) {
        log.error(exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(exception.getMessage(),
                                "Authentication Exception",
                                Instant.now(),
                                null
                        )
                );
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ErrorResponse> invalidInputExceptionHandler(InvalidInputException exception) {
        log.warn("Invalid Input: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(new ErrorResponse(exception.getMessage(),
                                HttpStatus.UNPROCESSABLE_CONTENT.name(),
                                Instant.now(),
                                null
                        )
                );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> noSuchElementExceptionHandler(NoSuchElementException exception) {
        log.error("Resource not found", exception);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(exception.getMessage(),
                                "Resource not found",
                                Instant.now(),
                                null
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> runtimeExceptionHandler(Exception exception) {
        log.error("An unexpected error occurred", exception);
        return ResponseEntity.internalServerError()
                .body(new ErrorResponse("An unexpected error occurred",
                                INTERNAL_SERVER_ERROR.name(),
                                Instant.now(),
                                null
                        )
                );
    }
}
