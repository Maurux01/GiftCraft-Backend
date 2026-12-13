
package com.giftcraft.giftcraft_api.excepction;

import java.util.LinkedHashMap;
import java.util.Map;

import com.giftcraft.giftcraft_api.dto.ErrorResponse;
import com.giftcraft.giftcraft_api.service.HttpCraftService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorDeErrores {

    private final HttpCraftService httpCraft;

    public ManejadorDeErrores(HttpCraftService httpCraft) {
        this.httpCraft = httpCraft;
    }

    /* Error de validacion de datos */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(
            MethodArgumentNotValidException error) {

        Map<String, String> campos = new LinkedHashMap<>();

        error.getBindingResult().getFieldErrors().forEach(campo ->
                campos.putIfAbsent(
                        campo.getField(),
                        campo.getDefaultMessage()
                )
        );

        return respuesta(
                HttpStatus.BAD_REQUEST,
                "Revisa los datos enviados.",
                campos
        );
    }

    /* JSON invalido */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido() {

        return respuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo JSON está vacío o es inválido."
        );
    }

    /* Credenciales incorrectas */
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> credenciales(
            CredencialesInvalidasException error) {

        return respuesta(
                HttpStatus.UNAUTHORIZED,
                error.getMessage()
        );
    }

    /* Contrasena invalida */
    @ExceptionHandler(ContrasenaInvalidaException.class)
    public ResponseEntity<ErrorResponse> contrasena(
            ContrasenaInvalidaException error) {

        return respuesta(
                HttpStatus.BAD_REQUEST,
                error.getMessage()
        );
    }

    /* Pedido invalido */
    @ExceptionHandler(PedidoInvalidoException.class)
    public ResponseEntity<ErrorResponse> pedidoInvalido(
            PedidoInvalidoException error) {

        return respuesta(
                HttpStatus.BAD_REQUEST,
                error.getMessage()
        );
    }

    /* Recurso no encontrado */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(
            RecursoNoEncontradoException error) {

        return respuesta(
                HttpStatus.NOT_FOUND,
                error.getMessage()
        );
    }

    /* Conflicto de informacion */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> conflicto(
            ConflictoException error) {

        return respuesta(
                HttpStatus.CONFLICT,
                error.getMessage()
        );
    }

    /* Restricciones de la base de datos */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> restriccion() {

        return respuesta(
                HttpStatus.CONFLICT,
                "Una restricción de la base impidió el cambio."
        );
    }

    /* Respuesta sin errores de campos */
    private ResponseEntity<ErrorResponse> respuesta(
            HttpStatus estado,
            String mensaje) {

        return respuesta(estado, mensaje, Map.of());
    }

    /* Respuesta centralizada con HTTP Craft */
    private ResponseEntity<ErrorResponse> respuesta(
            HttpStatus estado,
            String mensaje,
            Map<String, String> campos) {

        String imagen = httpCraft.obtenerImagen(estado.value());

        ErrorResponse error = ErrorResponse.de(
                estado.value(),
                mensaje,
                campos,
                imagen
        );

        return ResponseEntity.status(estado).body(error);
    }
}
