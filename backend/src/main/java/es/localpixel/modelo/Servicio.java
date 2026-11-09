package es.localpixel.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "servicio")
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    protected Servicio() {}

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }
}
