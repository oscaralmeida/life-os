package com.lifeos.infrastructure.web;

import com.lifeos.domain.NotFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, List<ValidationErrorItem>>> handleValidation(MethodArgumentNotValidException ex) {
        List<ValidationErrorItem> detail = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toItem)
                .toList();
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("detail", detail));
    }

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, List<ValidationErrorItem>>> handleIllegalArgument(IllegalArgumentException ex) {
        List<ValidationErrorItem> detail =
                List.of(new ValidationErrorItem(List.of("body", "title"), ex.getMessage(), "value_error"));
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("detail", detail));
    }

    private ValidationErrorItem toItem(FieldError error) {
        return new ValidationErrorItem(
                List.of("body", error.getField()),
                error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido",
                "value_error");
    }

    record ValidationErrorItem(List<Object> loc, String msg, String type) {}
}
