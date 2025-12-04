package org.example.authservice.exception;

import org.example.authservice.dto.response.JSendResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public JSendResponse handleUserNotFoundException(UserNotFoundException exception) {
        Map<String , Object> payload = new HashMap<>();
        payload.put("errorReason", exception.getMessage());
        return JSendResponse.fail(payload);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public JSendResponse handleIllegalArgumentException(IllegalArgumentException exception) {
        Map<String , Object> payload = new HashMap<>();
        payload.put("errorReason", exception.getMessage());
        return JSendResponse.fail(payload);
    }

    @ExceptionHandler(RuntimeException.class)
    public JSendResponse handleRuntimeException(RuntimeException exception) {
        // not exposing stacktrace
        return JSendResponse.error(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
    }

    @ExceptionHandler(Exception.class)
    public JSendResponse handleException(Exception exception) {
        return JSendResponse.error("Unexpected error", 500);
    }
}

