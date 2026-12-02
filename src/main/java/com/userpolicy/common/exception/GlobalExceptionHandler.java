package com.userpolicy.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({NotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundException(final NotFoundException exception, final HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(buildErrorResponse(HttpStatus.NOT_FOUND, "NOT_FOUND",
                List.of(exception.getMessage()), request));
    }

    @ExceptionHandler({NumberFormatException.class})
    public ResponseEntity<ErrorResponse> handleDuplicateException(final NumberFormatException exception, final HttpServletRequest request) {
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "NUMBER_FROMAT_VALIDATION",
                List.of(exception.getMessage()), request));
    }

    @ExceptionHandler({IllegalJsonException.class})
    public ResponseEntity<ErrorResponse> handleIllegalJsonException(final IllegalJsonException exception, final HttpServletRequest request) {
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST",
                List.of(exception.getMessage()), request));
    }

    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(final ConstraintViolationException exception, final HttpServletRequest request) {
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "CONSTRAINT_VIOLATION",
                exception.getConstraintViolations().stream().map(ConstraintViolation::getMessage).collect(Collectors.toList()), request));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(final MethodArgumentNotValidException exception, final HttpServletRequest request) {
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                exception.getAllErrors().stream().map(ObjectError::getDefaultMessage).collect(Collectors.toList()), request));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidationException(
            final HandlerMethodValidationException exception, final HttpServletRequest request) {
        final HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        if (exception.isForReturnValue()) {
            return ResponseEntity.status(status).body(buildErrorResponse(status, "INTERNAL_SERVER_ERROR",
                    List.of("Response validation failed."), request));
        }

        final List<String> messages = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();
        return ResponseEntity.status(status).body(buildErrorResponse(status, "VALIDATION_FAILED", messages, request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(
            final HttpMessageNotReadableException exception, final HttpServletRequest request) {
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "INVALID_REQUEST_BODY",
                List.of("Request body is missing, malformed, or does not match the expected JSON structure."), request));
    }

    private ErrorResponse buildErrorResponse(
            HttpStatus status,
            String error,
            List<String> messages,
            HttpServletRequest request) {

        return ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(error)
                .messages(messages)
                .path(request.getRequestURI())
                .build();
    }
}
