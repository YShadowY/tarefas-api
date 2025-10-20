package com.example.demo;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
    var erros = ex.getBindingResult().getFieldErrors().stream()
      .collect(Collectors.toMap(e -> e.getField(), e -> e.getDefaultMessage(), (a,b)->a));
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
      "message", "Dados inválidos",
      "erros", erros
    ));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> handleUnreadable(HttpMessageNotReadableException ex) {
    String detalhe = (ex.getMostSpecificCause() != null)
        ? ex.getMostSpecificCause().getMessage()
        : ex.getMessage();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
      "message", "Corpo da requisição inválido",
      "detalhe", detalhe
    ));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
      "message", "Parâmetro inválido",
      "parametro", ex.getName(),
      "valor", String.valueOf(ex.getValue())
    ));
  }
}
