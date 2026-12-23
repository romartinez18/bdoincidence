package com.bdo.incidence.exceptions;

import com.bdo.incidence.exceptions.incidencias.IncidenciaCerradaException;
import com.bdo.incidence.exceptions.incidencias.IncidenciaNoEncontradaException;
import com.bdo.incidence.exceptions.usuarios.UsuarioNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IncidenciaNoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> incidenciaNoEncontrada(
                                                                        IncidenciaNoEncontradaException ex
                                                                      ) {

        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> usuarioNoEncontrado(
                                                                    UsuarioNoEncontradoException ex
                                                                   ) {

        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IncidenciaCerradaException.class)
    public ResponseEntity<Map<String, Object>> incidenciaCerrada(
                                                                    IncidenciaCerradaException ex
                                                                 ) {

        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(
                                                            MethodArgumentNotValidException ex
                                                          ) {

        String message = ex.getBindingResult().getFieldErrors()
                                              .stream().findFirst()
                                              .map(error -> error.getDefaultMessage())
                                              .orElse("Los datos enviados no son válidos.");

        return error(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<Map<String, Object>> error(
                                                        HttpStatus status,
                                                        String message
                                                     ) {

        Map<String, Object> body = Map.of(
                                            "timestamp", LocalDateTime.now().toString(),
                                            "status", status.value(),
                                            "error", status.getReasonPhrase(),
                                            "message", message
                                        );

        return ResponseEntity.status(status).body(body);
    }
}
