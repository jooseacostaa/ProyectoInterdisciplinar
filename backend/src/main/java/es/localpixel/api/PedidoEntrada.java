package es.localpixel.api;

import tools.jackson.databind.JsonNode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

record PedidoEntrada(
        String nombre, String dominioDeseado, String descripcion, List<JsonNode> servicioIds) {
    List<Integer> validar() {
        validarTexto(nombre, 100, "nombre");
        validarTexto(dominioDeseado, 253, "dominioDeseado");
        validarTexto(descripcion, 1000, "descripcion");
        if (servicioIds == null || servicioIds.isEmpty()) {
            throw ApiError.invalido("servicioIds", "Selecciona al menos un servicio");
        }
        Set<Integer> ids = new HashSet<>();
        for (JsonNode nodo : servicioIds) {
            if (nodo == null
                    || !nodo.isIntegralNumber()
                    || !nodo.canConvertToInt()
                    || nodo.asInt() <= 0) {
                throw ApiError.invalido(
                        "servicioIds", "Los identificadores deben ser enteros positivos");
            }
            if (!ids.add(nodo.asInt())) {
                throw ApiError.invalido("servicioIds", "Los servicios no pueden repetirse");
            }
        }
        return servicioIds.stream().map(JsonNode::asInt).toList();
    }

    private static void validarTexto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank() || valor.codePointCount(0, valor.length()) > maximo) {
            throw ApiError.invalido(campo, "Introduce un texto de hasta " + maximo + " caracteres");
        }
    }
}
