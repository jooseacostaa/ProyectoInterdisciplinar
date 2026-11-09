package es.localpixel.api;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
class PedidosController {
    private final Pedidos pedidos;

    PedidosController(Pedidos pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping("/pedidos")
    List<Pedidos.PedidoVista> listar(
            HttpServletRequest request, @RequestParam(defaultValue = "") String nombre) {
        return pedidos.listar(SesionController.cliente(request), nombre);
    }

    @PostMapping("/pedidos")
    ResponseEntity<Pedidos.PedidoVista> crear(
            HttpServletRequest request, @RequestBody PedidoEntrada entrada) {
        Pedidos.PedidoVista creado = pedidos.crear(SesionController.cliente(request), entrada);
        return ResponseEntity.created(URI.create("/api/pedidos/" + creado.id())).body(creado);
    }

    @GetMapping("/pedidos/{id}")
    Pedidos.PedidoVista consultar(HttpServletRequest request, @PathVariable int id) {
        return pedidos.consultar(SesionController.cliente(request), id);
    }

    @PutMapping("/pedidos/{id}")
    Pedidos.PedidoVista modificar(
            HttpServletRequest request, @PathVariable int id, @RequestBody PedidoEntrada entrada) {
        return pedidos.modificar(SesionController.cliente(request), id, entrada);
    }

    @DeleteMapping("/pedidos/{id}")
    ResponseEntity<Void> eliminar(HttpServletRequest request, @PathVariable int id) {
        pedidos.eliminar(SesionController.cliente(request), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/servicios")
    List<Pedidos.ServicioVista> servicios(HttpServletRequest request) {
        SesionController.cliente(request);
        return pedidos.servicios();
    }
}
