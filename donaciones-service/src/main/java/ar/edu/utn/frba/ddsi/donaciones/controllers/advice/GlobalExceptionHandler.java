package ar.edu.utn.frba.ddsi.donaciones.controllers.advice;

import ar.edu.utn.frba.ddsi.donaciones.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
    registrarRechazoRecepcion(request, "RECURSO_NO_ENCONTRADO");
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ErrorResponse> handleRutaInexistente() {
    return build(HttpStatus.NOT_FOUND, "not_found", "La ruta solicitada no existe");
  }

  @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex, HttpServletRequest request) {
    registrarRechazoRecepcion(request,
        ex instanceof BusinessException negocio ? negocio.getCodigo() : "ARGUMENTO_INVALIDO");
    return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
  }

  // Validaciones de los DTOs de entrada (@NotBlank, @NotNull, etc.) y parametros que no se pudieron convertir
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
    registrarRechazoRecepcion(request, "CAMPOS_INVALIDOS");
    String mensaje = ex.getBindingResult().getFieldErrors().stream()
        .map(error -> error.getField() + ": " + (error.isBindingFailure() ? "valor inválido" : error.getDefaultMessage()))
        .collect(Collectors.joining("; "));
    return build(HttpStatus.BAD_REQUEST, "bad_request", mensaje);
  }

  // Body con JSON mal formado o parametros con un tipo invalido (ej. ?estado=OTRO)
  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
  public ResponseEntity<ErrorResponse> handleRequestInvalida(HttpServletRequest request) {
    registrarRechazoRecepcion(request, "FORMATO_INVALIDO");
    return build(HttpStatus.BAD_REQUEST, "bad_request", "La solicitud tiene datos con un formato inválido");
  }

  // Fotos que superan los limites configurados en el .properties
  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ErrorResponse> handleArchivoDemasiadoGrande(HttpServletRequest request) {
    registrarRechazoRecepcion(request, "ARCHIVO_DEMASIADO_GRANDE");
    return build(HttpStatus.BAD_REQUEST, "bad_request", "Cada imagen puede pesar hasta 5 MB");
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleMetodoNoSoportado(HttpRequestMethodNotSupportedException ex) {
    return build(HttpStatus.METHOD_NOT_ALLOWED, "method_not_allowed", "El método " + ex.getMethod() + " no está permitido en esta ruta");
  }

  // Lo lanza @PreAuthorize cuando el token no tiene el permiso
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccesoDenegado(AccessDeniedException ex) {
    return build(HttpStatus.FORBIDDEN, "forbidden", "No tenés permisos para realizar esta operación");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
    if (esRecepcion(request)) {
      log.error("flujo=recepcion_donacion resultado=fallida causa=ERROR_INTERNO", ex);
    } else {
      log.error("Error no controlado", ex);
    }
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Ocurrió un error interno");
  }

  private boolean esRecepcion(HttpServletRequest request) {
    return "POST".equals(request.getMethod())
        && (request.getContextPath() + "/donaciones-service/donaciones").equals(request.getRequestURI());
  }

  private void registrarRechazoRecepcion(HttpServletRequest request, String causa) {
    if (esRecepcion(request)) {
      log.warn("flujo=recepcion_donacion resultado=rechazada causa={}", causa);
    }
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
    return ResponseEntity.status(status)
        .body(new ErrorResponse(error, message, Instant.now()));
  }
}
