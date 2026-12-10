package com.uade.TPO_Ecommerce_Grupo6.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.uade.TPO_Ecommerce_Grupo6.model.dto.error.ErrorResponse;

/**
 * Convierte cada excepcion en una respuesta JSON (ErrorResponse) con el codigo
 * HTTP que corresponde. Asi los controllers no tienen try/catch y el cliente
 * recibe siempre el mismo formato de error.
 *
 * Los 401 y 403 de Spring Security pasan antes de llegar al controller: esos
 * los arma SecurityConfig con el mismo formato.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: el recurso pedido no existe.
    @ExceptionHandler({
            UsuarioNoEncontradoException.class,
            ProductoNoEncontradoException.class,
            CategoriaNoEncontradaException.class,
            CarritoNoEncontradoException.class,
            ItemCarritoNoEncontradoException.class,
            ImagenNoEncontradaException.class})
    public ResponseEntity<ErrorResponse> handleNoEncontrado(RuntimeException ex, WebRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Spring Boot 3.2+ lanza esta excepcion cuando la ruta no existe.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleRutaInexistente(NoResourceFoundException ex, WebRequest request) {
        return responder(HttpStatus.NOT_FOUND, "No existe la ruta pedida", request);
    }

    // 409: el pedido es valido pero choca con el estado actual.
    @ExceptionHandler({
            DatoDuplicadoException.class,
            StockInsuficienteException.class,
            CarritoYaExisteException.class,
            CategoriaConProductosException.class})
    public ResponseEntity<ErrorResponse> handleConflicto(RuntimeException ex, WebRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // Una restriccion de la base: no se manda el mensaje crudo de SQL.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegridad(DataIntegrityViolationException ex, WebRequest request) {
        return responder(HttpStatus.CONFLICT,
                "La operación no se puede completar porque el recurso está en uso", request);
    }

    // Dos compras simultaneas sobre el mismo producto (lo detecta @Version).
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConflictoDeVersion(
            ObjectOptimisticLockingFailureException ex, WebRequest request) {
        return responder(HttpStatus.CONFLICT,
                "Otro usuario modificó el producto al mismo tiempo. Volvé a intentar.", request);
    }

    // 401. Mismo mensaje si falla el email o la contraseña: asi no se puede
    // averiguar que emails estan registrados.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleCredencialesInvalidas(BadCredentialsException ex, WebRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos", request);
    }

    @ExceptionHandler(UsuarioNoAutenticadoException.class)
    public ResponseEntity<ErrorResponse> handleNoAutenticado(UsuarioNoAutenticadoException ex, WebRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    // 403: se sabe quien es, pero no es el dueño del recurso.
    @ExceptionHandler(AccesoNoAutorizadoException.class)
    public ResponseEntity<ErrorResponse> handleAccesoNoAutorizado(AccesoNoAutorizadoException ex, WebRequest request) {
        return responder(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    // 400: reglas de negocio sin excepcion propia (por ejemplo, checkout con el carrito vacio).
    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleReglaDeNegocio(RuntimeException ex, WebRequest request) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // 400: datos que no pasan las validaciones del DTO (@Valid).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidacion(MethodArgumentNotValidException ex, WebRequest request) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return responder(HttpStatus.BAD_REQUEST, "Validación fallida: " + detalle, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonInvalido(HttpMessageNotReadableException ex, WebRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo del pedido no es un JSON válido", request);
    }

    // Por ejemplo /api/productos/abc, donde se esperaba un numero.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTipoInvalido(MethodArgumentTypeMismatchException ex, WebRequest request) {
        return responder(HttpStatus.BAD_REQUEST,
                "El valor '" + ex.getValue() + "' no es válido para " + ex.getName(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleParametroFaltante(
            MissingServletRequestParameterException ex, WebRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parámetro " + ex.getParameterName(), request);
    }

    // 405: la ruta existe, pero no con ese metodo.
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMetodoNoSoportado(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED,
                "El método " + ex.getMethod() + " no está permitido en esta ruta", request);
    }

    // 415: el cuerpo no viene como application/json.
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNoSoportado(
            HttpMediaTypeNotSupportedException ex, WebRequest request) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "El cuerpo tiene que enviarse como application/json", request);
    }

    // 500: cualquier otra cosa. Se registra la traza en el log, pero al
    // cliente no se le muestra nada interno.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInesperado(Exception ex, WebRequest request) {
        log.error("Error no manejado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request);
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus status, String mensaje, WebRequest request) {
        String ruta = request.getDescription(false).replace("uri=", "");
        return new ResponseEntity<>(new ErrorResponse(mensaje, ruta, status.value()), status);
    }
}
