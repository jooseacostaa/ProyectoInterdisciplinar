package es.localpixel.api;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
class ErroresApi {
    @ExceptionHandler(ApiError.class)
    ResponseEntity<Map<String, String>> responder(ApiError error) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("mensaje", error.getMessage());
        if (error.campo != null) {
            cuerpo.put("campo", error.campo);
        }
        return ResponseEntity.status(error.estado).body(cuerpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> jsonIncorrecto() {
        return responder(ApiError.invalido(null, "El cuerpo JSON es incorrecto"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<Map<String, String>> parametroIncorrecto(
            MethodArgumentTypeMismatchException error) {
        return responder(
                ApiError.invalido(error.getName(), "El parámetro tiene un formato incorrecto"));
    }
}
