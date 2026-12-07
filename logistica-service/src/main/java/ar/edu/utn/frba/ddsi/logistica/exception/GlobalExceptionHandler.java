package ar.edu.utn.frba.ddsi.logistica.exception;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    record ErrorDeValidacion(String campo, String mensaje) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public List<ErrorDeValidacion> handleValidationErrors(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .map(this::toError)
                .toList();
    }

    record ErrorNoEncontrado(String mensaje) {}

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorNoEncontrado handleNoEncontrado(ResourceNotFoundException ex) {
        return new ErrorNoEncontrado(ex.getMessage());
    }

    private ErrorDeValidacion toError(FieldError fieldError) {
        return new ErrorDeValidacion(fieldError.getField(), fieldError.getDefaultMessage());
    }
}