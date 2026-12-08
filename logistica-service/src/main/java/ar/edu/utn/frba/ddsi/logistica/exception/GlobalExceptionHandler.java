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

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String prohibido(RuntimeException ex) { return ex.getMessage(); }
    @ExceptionHandler(value = ResourceNotFoundException.class, produces = "text/plain")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String inexistente(ResourceNotFoundException ex) { return ex.getMessage(); }
    @ExceptionHandler({IllegalArgumentException.class, ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalido(RuntimeException ex) { return ex.getMessage(); }
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflicto(RuntimeException ex) { return ex.getMessage(); }

    record ErrorDeValidacion(String campo, String mensaje) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public List<ErrorDeValidacion> handleValidationErrors(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .map(this::toError)
                .toList();
    }

    record ErrorNoEncontrado(String mensaje) {}

    // Respuesta por defecto; text/plain se resuelve mediante el handler específico.
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorNoEncontrado handleNoEncontrado(ResourceNotFoundException ex) {
        return new ErrorNoEncontrado(ex.getMessage());
    }

    private ErrorDeValidacion toError(FieldError fieldError) {
        return new ErrorDeValidacion(fieldError.getField(), fieldError.getDefaultMessage());
    }
}