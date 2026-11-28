package com.example.huellas.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Respuestas de error en JSON solo para los controladores de este paquete. */
@RestControllerAdvice(basePackages = "com.example.huellas.api")
public class ApiExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiDtos.ErrorDto> credenciales(BadCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiDtos.ErrorDto("Correo o contraseña incorrectos."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiDtos.ErrorDto> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new ApiDtos.ErrorDto(e.getMessage()));
    }
}
