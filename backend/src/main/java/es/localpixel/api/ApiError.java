package es.localpixel.api;

final class ApiError extends RuntimeException {
    final int estado;
    final String campo;

    ApiError(int estado, String campo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.campo = campo;
    }

    static ApiError invalido(String campo, String mensaje) {
        return new ApiError(400, campo, mensaje);
    }
}
