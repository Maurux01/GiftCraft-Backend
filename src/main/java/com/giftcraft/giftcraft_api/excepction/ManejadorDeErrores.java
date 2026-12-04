package com.giftcraft.giftcraft_api.excepction;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class ManejadorDeErrores {
    public record ErrorApi(String mensaje, Map<String, String> campos) {}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException error) {
        Map<String, String> campos = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors().forEach(campo ->
                campos.putIfAbsent(campo.getField(), campo.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorApi("Revisa los datos enviados.", campos));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorApi> jsonInvalido() {
        return respuesta(HttpStatus.BAD_REQUEST, "El cuerpo JSON está vacío o es inválido.");
    }
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorApi> credenciales(CredencialesInvalidasException error) {
        return respuesta(HttpStatus.UNAUTHORIZED, error.getMessage());
    }
    @ExceptionHandler(ContrasenaInvalidaException.class)
    public ResponseEntity<ErrorApi> contrasena(ContrasenaInvalidaException error) {
        return respuesta(HttpStatus.BAD_REQUEST, error.getMessage());
    }
    @ExceptionHandler(PedidoInvalidoException.class)
    public ResponseEntity<ErrorApi> pedidoInvalido(PedidoInvalidoException error) {
        return respuesta(HttpStatus.BAD_REQUEST, error.getMessage());
    }
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorApi> noEncontrado(RecursoNoEncontradoException error) {
        return respuesta(HttpStatus.NOT_FOUND, error.getMessage());
    }
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorApi> conflicto(ConflictoException error) {
        return respuesta(HttpStatus.CONFLICT, error.getMessage());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> restriccion() {
        return respuesta(HttpStatus.CONFLICT, "Una restricción de la base impidió el cambio.");
    }
    private ResponseEntity<ErrorApi> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorApi(mensaje, Map.of()));
    }
}