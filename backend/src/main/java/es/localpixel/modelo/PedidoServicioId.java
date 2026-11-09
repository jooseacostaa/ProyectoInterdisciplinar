package es.localpixel.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record PedidoServicioId(
        @Column(name = "pedido_id", nullable = false) Integer pedidoId,
        @Column(name = "servicio_id", nullable = false) Integer servicioId)
        implements Serializable {}
