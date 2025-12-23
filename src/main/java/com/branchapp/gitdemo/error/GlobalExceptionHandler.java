package com.branchapp.gitdemo.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.concurrent.CompletionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiError> handleValidation(
      ConstraintViolationException ex, HttpServletRequest req) {
    log.warn("Validation failed. path={} message={}", req.getRequestURI(), ex.getMessage());
    int status = 400;
    return ResponseEntity.status(status)
        .body(ApiError.of(status, "Invalid username.", req.getRequestURI()));
  }

  @ExceptionHandler(UpstreamException.class)
  public ResponseEntity<ApiError> handleUpstream(UpstreamException ex, HttpServletRequest req) {
    // If it’s 404 or 429, warn; otherwise error.
    if (ex.status() == 404 || ex.status() == 429) {
      log.warn(
          "Request failed. path={} status={} message={}",
          req.getRequestURI(),
          ex.status(),
          ex.getMessage());
    } else {
      log.error(
          "Request failed. path={} status={} message={}",
          req.getRequestURI(),
          ex.status(),
          ex.getMessage(),
          ex);
    }

    return ResponseEntity.status(ex.status())
        .body(ApiError.of(ex.status(), ex.getMessage(), req.getRequestURI()));
  }

  @ExceptionHandler(ResourceAccessException.class)
  public ResponseEntity<ApiError> handleResourceAccess(
      ResourceAccessException ex, HttpServletRequest req) {
    log.error("Upstream unavailable. path={} message={}", req.getRequestURI(), ex.getMessage(), ex);
    int status = 503;
    return ResponseEntity.status(status)
        .body(
            ApiError.of(
                status, "GitHub is unavailable (timeout/connection).", req.getRequestURI()));
  }

  @ExceptionHandler(CompletionException.class)
  public ResponseEntity<ApiError> handleCompletion(CompletionException ex, HttpServletRequest req) {
    // CompletableFuture.join() wraps exceptions
    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

    // If we threw UpstreamException inside the CF, unwrap and reuse handler
    if (cause instanceof UpstreamException upstream) {
      return handleUpstream(upstream, req);
    }

    log.error("Unexpected async failure. path={}", req.getRequestURI(), cause);
    int status = 500;
    return ResponseEntity.status(status)
        .body(ApiError.of(status, "Unexpected error.", req.getRequestURI()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleFallback(Exception ex, HttpServletRequest req) {
    log.error("Unexpected error. path={}", req.getRequestURI(), ex);
    int status = 500;
    return ResponseEntity.status(status)
        .body(ApiError.of(status, "Unexpected error.", req.getRequestURI()));
  }
}
