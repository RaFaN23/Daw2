package es.safareyes.parkingapp.exception;

import es.safareyes.parkingapp.dtos.errorRespuestaDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<errorRespuestaDTO> controlarErroresValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<String> errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .toList();

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Los datos enviados no son validos",
                request.getRequestURI(),
                errores
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<errorRespuestaDTO> controlarErroresService(
            ResponseStatusException ex,
            HttpServletRequest request) {

        HttpStatus estado = HttpStatus.valueOf(ex.getStatusCode().value());

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                estado.value(),
                estado.getReasonPhrase(),
                ex.getReason(),
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(estado).body(respuesta);
    }

    // Errores cuando el JSON enviado no se puede leer
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<errorRespuestaDTO> controlarJsonIncorrecto(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "El JSON enviado no es correcto o tiene un formato invalido",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    // Login con email o contraseña incorrectos: mismo mensaje para los dos casos
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<errorRespuestaDTO> controlarCredencialesIncorrectas(
            BadCredentialsException ex,
            HttpServletRequest request) {

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                "El email o la contraseña no son correctos",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
    }

    // Login de una cuenta con activo = false
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<errorRespuestaDTO> controlarCuentaDesactivada(
            DisabledException ex,
            HttpServletRequest request) {

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                "Esta cuenta está desactivada. Habla con el administrador",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
    }

    // Sin este manejador, el de Exception se tragaría los @PreAuthorize y daría un 500
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<errorRespuestaDTO> controlarAccesoDenegado(
            AccessDeniedException ex,
            HttpServletRequest request) {

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                "Tu cuenta no tiene permisos para esta operación",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
    }

    // Cualquier otro error no controlado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<errorRespuestaDTO> controlarOtrosErrores(
            Exception ex,
            HttpServletRequest request) {

        errorRespuestaDTO respuesta = new errorRespuestaDTO(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Ha ocurrido un error interno en el servidor",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
    }
}