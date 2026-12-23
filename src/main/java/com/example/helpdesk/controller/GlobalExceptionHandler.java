package com.example.helpdesk.controller;

import com.example.helpdesk.exception.ChamadoNotFoundException;
import com.example.helpdesk.model.StatusChamado;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/**
 * Converte exceções em respostas JSON com o campo {@code erro} (400 ou 404).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ChamadoNotFoundException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(ChamadoNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .orElse("Dados inválidos");
        return ResponseEntity.badRequest().body(Map.of("erro", mensagem));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tratarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String mensagem = "status".equals(ex.getName())
                ? statusInvalido(ex.getValue())
                : "Valor inválido para '" + ex.getName() + "': " + ex.getValue();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", mensagem));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        String mensagem = ex.getCause() instanceof InvalidFormatException causa
                && causa.getTargetType() == StatusChamado.class
                ? statusInvalido(causa.getValue())
                : "Corpo da requisição ausente ou inválido";
        return ResponseEntity.badRequest().body(Map.of("erro", mensagem));
    }

    private String statusInvalido(Object valor) {
        return "Valor inválido para 'status': " + valor + ". Use ABERTO, EM_ANDAMENTO ou FECHADO";
    }
}
