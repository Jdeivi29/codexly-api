package com.codexly.config;

import com.codexly.common.dto.ResponseDto;
import com.codexly.common.exception.BaseCoreException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseCoreException.class)
    public ResponseEntity<ResponseDto<Void>> handleCore(BaseCoreException ex) {
        return ResponseEntity.status(ex.getCode()).body(ex.getResponseDto());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDto<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
                .body(ResponseDto.<Void>builder()
                        .code(400)
                        .message(message != null && !message.isBlank() ? message : "Validation error")
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.internalServerError()
                .body(ResponseDto.<Void>builder()
                        .code(500)
                        .message("Internal server error")
                        .build());
    }
}
