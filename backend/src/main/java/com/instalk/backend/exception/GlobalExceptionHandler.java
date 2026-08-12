package com.instalk.backend.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j; // 1. Thêm import này
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  // Validation (@Valid)
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> fieldErrors = new HashMap<>();
    for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
      fieldErrors.put(fe.getField(), fe.getDefaultMessage());
    }
    return buildResponse(HttpStatus.BAD_REQUEST, "MSG08", fieldErrors.toString());
  }

  // Business logic  (IllegalArgumentException)
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalArg(IllegalArgumentException ex) {
    log.warn("Lỗi nghiệp vụ (IllegalArgument): {}", ex.getMessage()); // Log cảnh báo nhẹ
    return buildResponse(HttpStatus.BAD_REQUEST, "ERROR", ex.getMessage());
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
    log.warn("Lỗi trạng thái hệ thống (IllegalState): {}", ex.getMessage());
    return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "ERROR", ex.getMessage());
  }

  // Not found
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
    log.warn("Không tìm thấy tài nguyên: {}", ex.getMessage());
    return buildResponse(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
  }

  // Fallback (bug 500)
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
    log.error("Hệ thống gặp lỗi nghiêm trọng (500):", ex);

    String debugMessage = "Đã xảy ra lỗi hệ thống: " + ex.getMessage();
    return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", debugMessage);
  }

  @ExceptionHandler(PasswordResetCooldownException.class)
  public ResponseEntity<Map<String, Object>> handleCooldown(PasswordResetCooldownException ex) {
    log.warn("Yêu cầu reset password bị chặn do cooldown: {}", ex.getMessage());

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now().toString());
    body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
    body.put("code", "COOLDOWN_ACTIVE");
    body.put("message", ex.getMessage());
    body.put("remainingSeconds", ex.getRemainingSeconds());

    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(body);
  }

  private ResponseEntity<Map<String, Object>> buildResponse(
      HttpStatus status, String code, String message) {
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now().toString());
    body.put("status", status.value());
    body.put("code", code);
    body.put("message", message);
    return ResponseEntity.status(status).body(body);
  }
}
