package es.safareyes.parkingapp.exception;

import es.safareyes.parkingapp.dtos.errorRespuestaDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Errores de validacion de los DTO (@NotBlank, @Pattern, etc.)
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

    // Errores lanzados desde los Services con ResponseStatusException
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