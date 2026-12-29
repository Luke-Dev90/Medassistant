package com.lukedev90.medassistant.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.time.format.DateTimeParseException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<String> handRestClientException(RestClientException e){
        log.warn("Error consultando API Externa: {} ", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("El servicio externo no está disponible en este momento.");
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<String> handDateTimeFormatException(DateTimeParseException e){
        log.warn("Error al parsear la fecha solicitada: {}", e.getMessage());
        return ResponseEntity.badRequest().body("Formato de fecha inválido. Use el formato yyyy-MM-dd");
    }
}
