package com.seuusuario.forumhub.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handle(MethodArgumentNotValidException ex) {
    var field = ex.getBindingResult().getFieldErrors().stream()
      .findFirst()
      .map(f -> f.getField()+": "+f.getDefaultMessage())
      .orElse("Requisição inválida");
    return ResponseEntity.badRequest().body(Map.of("erro", field));
  }
}
