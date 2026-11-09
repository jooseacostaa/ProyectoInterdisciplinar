package es.localpixel.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "pedido_servicio")
public class PedidoServicio {
    @EmbeddedId private PedidoServicioId id;

    @MapsId("pedidoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @MapsId("servicioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    protected PedidoServicio() {}

    public PedidoServicio(Pedido pedido, Servicio servicio) {
        this.pedido = pedido;
        this.servicio = servicio;
        this.id = new PedidoServicioId(pedido.getId(), servicio.getId());
    }
}
