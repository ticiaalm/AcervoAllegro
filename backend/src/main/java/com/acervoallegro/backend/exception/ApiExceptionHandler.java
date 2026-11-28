package com.acervoallegro.backend.exception;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> tratarErro(
        ResponseStatusException erro
    ) {
        return ResponseEntity
            .status(erro.getStatusCode())
            .body(Map.of("mensagem",
                erro.getReason() == null
                    ? "Ocorreu um erro."
                    : erro.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarValidacao(
        MethodArgumentNotValidException erro
    ) {

        String mensagem = erro.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(campo -> campo.getDefaultMessage())
            .orElse("Dados inválidos.");

        return ResponseEntity
            .badRequest()
            .body(Map.of("mensagem", mensagem));
    }
}