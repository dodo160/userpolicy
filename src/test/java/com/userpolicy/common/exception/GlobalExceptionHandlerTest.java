package com.userpolicy.common.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private static final String REQUEST_PATH = "/rule/addrules";

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", REQUEST_PATH);

    private static void assertError(ResponseEntity<ErrorResponse> response, HttpStatus status,
                                    String error, List<String> messages) {
        assertEquals(status, response.getStatusCode());
        final ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(status.value(), body.getStatus());
        assertEquals(error, body.getError());
        assertEquals(messages, body.getMessages());
        assertEquals(REQUEST_PATH, body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handlesNotFoundTest() {
        final var response = handler.handleNotFoundException(new NotFoundException("Rule not found"), request);

        assertError(response, HttpStatus.NOT_FOUND, "NOT_FOUND", List.of("Rule not found"));
    }

    @Test
    void handlesInvalidNumberTest() {
        final var response = handler.handleDuplicateException(new NumberFormatException("Invalid integer value"), request);

        assertError(response, HttpStatus.BAD_REQUEST, "NUMBER_FROMAT_VALIDATION", List.of("Invalid integer value"));
    }

    @Test
    void handlesIllegalJsonTest() {
        final var response = handler.handleIllegalJsonException(new IllegalJsonException("Missing rule type"), request);

        assertError(response, HttpStatus.BAD_REQUEST, "BAD_REQUEST", List.of("Missing rule type"));
    }

    @Test
    void handlesConstraintViolationTest() {
        final ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("Missing rule name");
        final var exception = new ConstraintViolationException(Set.of(violation));

        final var response = handler.handleConstraintViolationException(exception, request);

        assertError(response, HttpStatus.BAD_REQUEST, "CONSTRAINT_VIOLATION", List.of("Missing rule name"));
    }

    @Test
    void handlesInvalidArgumentTest() {
        final var exception = mock(MethodArgumentNotValidException.class);
        when(exception.getAllErrors()).thenReturn(List.of(
                new ObjectError("rule", "Missing rule id"),
                new ObjectError("rule", "Missing rule name")));

        final var response = handler.handleMethodArgumentNotValidException(exception, request);

        assertError(response, HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                List.of("Missing rule id", "Missing rule name"));
    }

    @Test
    void handlesInvalidMethodParametersTest() {
        final var exception = mock(HandlerMethodValidationException.class);
        final var firstResult = mock(ParameterValidationResult.class);
        final var secondResult = mock(ParameterValidationResult.class);
        when(exception.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(exception.getParameterValidationResults()).thenReturn(List.of(firstResult, secondResult));
        when(firstResult.getResolvableErrors()).thenReturn(List.of(new ObjectError("rule", "Missing rule id")));
        when(secondResult.getResolvableErrors()).thenReturn(List.of(new ObjectError("rule", "Missing rule name")));

        final var response = handler.handleMethodValidationException(exception, request);

        assertError(response, HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                List.of("Missing rule id", "Missing rule name"));
    }

    @Test
    void handlesInvalidMethodReturnValueTest() {
        final var exception = mock(HandlerMethodValidationException.class);
        when(exception.isForReturnValue()).thenReturn(true);
        when(exception.getStatusCode()).thenReturn(HttpStatus.INTERNAL_SERVER_ERROR);

        final var response = handler.handleMethodValidationException(exception, request);

        assertError(response, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
                List.of("Response validation failed."));
    }

    @Test
    void handlesUnreadableRequestBodyTest() {
        final var exception = mock(HttpMessageNotReadableException.class);

        final var response = handler.handleUnreadableBody(exception, request);

        assertError(response, HttpStatus.BAD_REQUEST, "INVALID_REQUEST_BODY",
                List.of("Request body is missing, malformed, or does not match the expected JSON structure."));
    }
}
