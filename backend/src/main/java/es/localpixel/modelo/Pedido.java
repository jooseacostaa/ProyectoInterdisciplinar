package es.localpixel.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "pedido")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "dominio_deseado", nullable = false, length = 253)
    private String dominioDeseado;

    @Column(name = "descripcion", nullable = false, length = 1000)
    private String descripcion;

    protected Pedido() {}

    public Pedido(Cliente cliente) {
        this.cliente = cliente;
    }

    public void actualizar(String nombre, String dominioDeseado, String descripcion) {
        this.nombre = nombre;
        this.dominioDeseado = dominioDeseado;
        this.descripcion = descripcion;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDominioDeseado() {
        return dominioDeseado;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
