package es.localpixel.api;

import es.localpixel.modelo.Cliente;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/sesion")
class SesionController {
    private static final String CLIENTE_ID = "clienteId";

    record Credenciales(String correo, String password) {}

    record Registro(String nombre, String correo, String password, String confirmacion) {}

    private static final Pattern CORREO = Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");

    private final EntityManager em;
    private final Clientes clientes;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    SesionController(EntityManager em, Clientes clientes) {
        this.em = em;
        this.clientes = clientes;
    }

    @PostMapping("/registro")
    ResponseEntity<Void> registrar(@RequestBody Registro datos) {
        String nombre = datos.nombre() == null ? "" : datos.nombre().strip();
        String correo = datos.correo() == null ? "" : datos.correo().strip();
        String password = datos.password();
        if (nombre.isEmpty() || nombre.codePointCount(0, nombre.length()) > 80) {
            throw ApiError.invalido("nombre", "Introduce un nombre de hasta 80 caracteres");
        }
        if (correo.length() > 254 || !CORREO.matcher(correo).matches()) {
            throw ApiError.invalido("correo", "Introduce un correo válido de hasta 254 caracteres");
        }
        if (password == null
                || password.codePointCount(0, password.length()) < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw ApiError.invalido(
                    "password", "Usa al menos 8 caracteres y un máximo de 72 bytes");
        }
        if (!password.equals(datos.confirmacion())) {
            throw ApiError.invalido("confirmacion", "Las contraseñas deben coincidir");
        }
        try {
            clientes.saveAndFlush(new Cliente(nombre, correo, bcrypt.encode(password)));
        } catch (DataIntegrityViolationException error) {
            if (error.getMostSpecificCause() instanceof java.sql.SQLException sql
                    && sql.getErrorCode() == 1062) {
                throw new ApiError(409, "correo", "El correo ya está registrado");
            }
            throw error;
        }
        return ResponseEntity.status(201).build();
    }

    @PostMapping
    ResponseEntity<Void> iniciar(@RequestBody Credenciales datos, HttpServletRequest request) {
        if (datos.correo() == null || datos.correo().isBlank() || datos.password() == null) {
            throw ApiError.invalido(null, "Introduce el correo y la contraseña");
        }
        Cliente cliente =
                em
                        .createQuery("from Cliente c where c.correo = :correo", Cliente.class)
                        .setParameter("correo", datos.correo().strip())
                        .getResultList()
                        .stream()
                        .findFirst()
                        .orElseThrow(SesionController::credencialesIncorrectas);
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !bcrypt.matches(datos.password(), cliente.getPasswordHash())) {
            throw credencialesIncorrectas();
        }
        cerrar(request);
        request.getSession().setAttribute(CLIENTE_ID, cliente.getId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    ResponseEntity<Void> cerrar(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    ResponseEntity<Void> consultar(HttpServletRequest request) {
        cliente(request);
        return ResponseEntity.noContent().build();
    }

    static int cliente(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(CLIENTE_ID) instanceof Integer id) {
            return id;
        }
        throw new ApiError(401, null, "Inicia sesión para continuar");
    }

    private static ApiError credencialesIncorrectas() {
        return new ApiError(401, null, "Correo o contraseña incorrectos");
    }
}
