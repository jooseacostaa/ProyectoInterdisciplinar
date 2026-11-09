package es.localpixel.api;

import es.localpixel.modelo.Cliente;
import es.localpixel.modelo.Pedido;
import es.localpixel.modelo.PedidoServicio;
import es.localpixel.modelo.Servicio;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
class Pedidos {
    record ServicioVista(Integer id, String nombre) {}

    record PedidoVista(
            Integer id,
            String nombre,
            String dominioDeseado,
            String descripcion,
            List<ServicioVista> servicios) {}

    private final EntityManager em;

    Pedidos(EntityManager em) {
        this.em = em;
    }

    @Transactional(readOnly = true)
    public List<PedidoVista> listar(int cliente, String nombre) {
        return em
                .createQuery(
                        """
                        select p from Pedido p where p.cliente.id = :cliente
                        and locate(:nombre, lower(p.nombre)) > 0 order by p.id
                        """,
                        Pedido.class)
                .setParameter("cliente", cliente)
                .setParameter("nombre", nombre.toLowerCase(Locale.ROOT))
                .getResultList()
                .stream()
                .map(this::vista)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoVista consultar(int cliente, int id) {
        return vista(buscar(cliente, id, LockModeType.NONE));
    }

    @Transactional
    public PedidoVista crear(int cliente, PedidoEntrada entrada) {
        List<Servicio> servicios = seleccionarServicios(entrada.validar());
        Pedido pedido = new Pedido(em.getReference(Cliente.class, cliente));
        actualizarDatos(pedido, entrada);
        em.persist(pedido);
        asociar(pedido, servicios);
        return vista(pedido, servicios);
    }

    @Transactional
    public PedidoVista modificar(int cliente, int id, PedidoEntrada entrada) {
        Pedido pedido = buscar(cliente, id, LockModeType.PESSIMISTIC_WRITE);
        List<Servicio> servicios = seleccionarServicios(entrada.validar());
        actualizarDatos(pedido, entrada);
        em.createQuery("delete from PedidoServicio ps where ps.id.pedidoId = :id")
                .setParameter("id", id)
                .executeUpdate();
        asociar(pedido, servicios);
        return vista(pedido, servicios);
    }

    @Transactional
    public void eliminar(int cliente, int id) {
        em.remove(buscar(cliente, id, LockModeType.PESSIMISTIC_WRITE));
    }

    @Transactional(readOnly = true)
    public List<ServicioVista> servicios() {
        return em
                .createQuery("from Servicio s order by s.id", Servicio.class)
                .getResultList()
                .stream()
                .map(Pedidos::vistaServicio)
                .toList();
    }

    private Pedido buscar(int cliente, int id, LockModeType bloqueo) {
        if (id <= 0) {
            throw ApiError.invalido("id", "El identificador debe ser positivo");
        }
        return em
                .createQuery(
                        "from Pedido p where p.id = :id and p.cliente.id = :cliente", Pedido.class)
                .setParameter("id", id)
                .setParameter("cliente", cliente)
                .setLockMode(bloqueo)
                .getResultList()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ApiError(404, null, "Pedido no encontrado"));
    }

    private List<Servicio> seleccionarServicios(List<Integer> ids) {
        List<Servicio> servicios =
                em.createQuery("from Servicio s where s.id in :ids order by s.id", Servicio.class)
                        .setParameter("ids", ids)
                        .getResultList();
        if (servicios.size() != ids.size()) {
            throw ApiError.invalido("servicioIds", "Algún servicio no existe");
        }
        return servicios;
    }

    private void asociar(Pedido pedido, List<Servicio> servicios) {
        for (Servicio servicio : servicios) {
            em.persist(new PedidoServicio(pedido, servicio));
        }
    }

    private static void actualizarDatos(Pedido pedido, PedidoEntrada entrada) {
        pedido.actualizar(entrada.nombre(), entrada.dominioDeseado(), entrada.descripcion());
    }

    private PedidoVista vista(Pedido pedido) {
        List<Servicio> servicios =
                em.createQuery(
                                """
                                select ps.servicio from PedidoServicio ps
                                where ps.id.pedidoId = :id order by ps.id.servicioId
                                """,
                                Servicio.class)
                        .setParameter("id", pedido.getId())
                        .getResultList();
        return vista(pedido, servicios);
    }

    private static PedidoVista vista(Pedido pedido, List<Servicio> servicios) {
        return new PedidoVista(
                pedido.getId(),
                pedido.getNombre(),
                pedido.getDominioDeseado(),
                pedido.getDescripcion(),
                servicios.stream().map(Pedidos::vistaServicio).toList());
    }

    private static ServicioVista vistaServicio(Servicio servicio) {
        return new ServicioVista(servicio.getId(), servicio.getNombre());
    }
}
