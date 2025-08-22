package br.com.hugo.habilitacao_onu_new.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
@Profile(value = {"test", "prod"})
public class CustomExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request) {

        if (ex.getCause().getMessage().contains("Cannot deserialize value of type `br.com.hugo.habilitacao_onu.enums.Office`")) {
            return ResponseEntity.badRequest().body("Cargo inválido!");
        }
        ex.printStackTrace();
        return ResponseEntity.badRequest().body("Erro na requisição!");
    }
}
