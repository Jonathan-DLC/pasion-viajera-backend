package com.pasionviajera.api.exception;

import com.pasionviajera.api.pasarela.DatoPagoInvalidoException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class ManejadorDeErrores {
    private static final Logger log = LoggerFactory.getLogger(ManejadorDeErrores.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail datosInvalidos(MethodArgumentNotValidException error) {
        Map<String, String> campos = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors()
                .forEach(campo -> campos.putIfAbsent(campo.getField(), campo.getDefaultMessage()));
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revisa los campos indicados.");
        problema.setTitle("Datos invalidos");
        problema.setProperty("campos", campos);
        return problema;
    }

    @ExceptionHandler(DatoPagoInvalidoException.class)
    public ProblemDetail datoPagoInvalido(DatoPagoInvalidoException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
        problema.setTitle("Datos de pago invalidos");
        problema.setProperty("campos", Map.of(error.getCampo(), error.getMessage()));
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonInvalido(HttpMessageNotReadableException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no tiene un formato valido.");
        problema.setTitle("Solicitud invalida");
        return problema;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ProblemDetail parametroInvalido(Exception error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El parametro enviado no es valido.");
        problema.setTitle("Solicitud invalida");
        return problema;
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail errorDeNegocio(ResponseStatusException error) {
        HttpStatus estado = HttpStatus.resolve(error.getStatusCode().value());
        if (estado == null) {
            estado = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String mensaje = error.getReason();
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "Ocurrio un error al procesar la solicitud.";
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, mensaje);
        problema.setTitle(estado.getReasonPhrase());
        return problema;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail noEncontrado(NoResourceFoundException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "La ruta solicitada no existe.");
        problema.setTitle("No encontrado");
        return problema;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail metodoNoPermitido(HttpRequestMethodNotSupportedException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.METHOD_NOT_ALLOWED,
                "El metodo HTTP no esta permitido para esta ruta.");
        problema.setTitle("Metodo no permitido");
        return problema;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflictoDatos(DataIntegrityViolationException error) {
        log.warn("Conflicto de integridad al guardar los datos ({})", error.getMostSpecificCause().getClass().getSimpleName());
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "No se pudo guardar la información porque hay un conflicto con los datos.");
        problema.setTitle("Conflicto de datos");
        return problema;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accesoDenegado(AccessDeniedException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                "No tienes permisos para realizar esta accion.");
        problema.setTitle("Acceso denegado");
        return problema;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail noAutenticado(AuthenticationException error) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion para continuar.");
        problema.setTitle("No autenticado");
        return problema;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail errorGeneral(Exception error) {
        log.error("Error inesperado en la API", error);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error interno. Intenta mas tarde.");
        problema.setTitle("Error interno");
        return problema;
    }
}
