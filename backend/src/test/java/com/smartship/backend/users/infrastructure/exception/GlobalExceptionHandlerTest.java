package com.smartship.backend.users.infrastructure.exception;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.exception.PackageNotFoundException;
import com.smartship.backend.shared.exception.ErrorResponse;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testHandleUserNotFound() {
        ResponseEntity<ErrorResponse> res = handler.handleUserNotFound(new UserNotFoundException("User not found"));
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals("User not found", res.getBody().error());
    }

    @Test
    void testHandlePackageNotFound() {
        ResponseEntity<ErrorResponse> res = handler.handlePackageNotFound(new PackageNotFoundException("Pk not found"));
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void testHandleInvalidState() {
        ResponseEntity<ErrorResponse> res = handler.handleInvalidPackageState(new InvalidPackageStateException("Invalid state"));
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    void testHandleBadCredentials() {
        ResponseEntity<ErrorResponse> res = handler.handleBadCredentials(new BadCredentialsException("bad creds"));
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
    }

    @Test
    void testHandleGenericException() {
        ResponseEntity<ErrorResponse> res = handler.handleGenericException(new Exception("Unknown"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void testHandleValidationException() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "field", "error message");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        ResponseEntity<Map<String, String>> res = handler.handleValidationExceptions(ex);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("error message", res.getBody().get("field"));
    }
}
