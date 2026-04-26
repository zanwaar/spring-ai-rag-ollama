package com.techie.springai.rag.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NonTransientAiException.class)
    ResponseEntity<ApiErrorResponse> handleNonTransientAiException(NonTransientAiException exception,
                                                                   HttpServletRequest request) {
        HttpStatus status = isAuthenticationFailure(exception)
                ? HttpStatus.BAD_GATEWAY
                : HttpStatus.SERVICE_UNAVAILABLE;

        String code = isAuthenticationFailure(exception)
                ? "upstream_authentication_error"
                : "upstream_ai_error";

        String message = isAuthenticationFailure(exception)
                ? "Autentikasi ke AI provider gagal. Periksa API key atau konfigurasi provider."
                : "AI provider gagal memproses permintaan.";

        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(
                        OffsetDateTime.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        code,
                        message,
                        request.getRequestURI()
                ));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiErrorResponse> handleResponseStatusException(ResponseStatusException exception,
                                                                   HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(
                        OffsetDateTime.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        "request_error",
                        exception.getReason(),
                        request.getRequestURI()
                ));
    }

    private boolean isAuthenticationFailure(NonTransientAiException exception) {
        String message = exception.getMessage();
        if (message == null) {
            return false;
        }

        String normalized = message.toLowerCase();
        return normalized.contains("401")
                || normalized.contains("authentication")
                || normalized.contains("api key")
                || normalized.contains("unauthorized");
    }
}
