package com.equipo.owasp.sitio.publicaciones;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints del muro.
 * - POST /api/publicaciones: publica un comentario.
 * - GET /api/publicaciones/vulnerable: devuelve los comentarios tal como se guardaron, sin escapar.
 * - GET /api/publicaciones/seguro: devuelve los comentarios escapados.
 */
@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionesControlador {

    private final PublicacionesServicio servicio;

    public PublicacionesControlador(PublicacionesServicio servicio) {
        this.servicio = servicio;
    }

    public record NuevaPublicacion(String autor, String contenido) {}

    @PostMapping
    public Map<String, Object> publicar(@RequestBody NuevaPublicacion req) {
        servicio.publicar(req.autor(), req.contenido());
        return Map.of("guardado", true);
    }

    @GetMapping("/vulnerable")
    public List<Publicacion> vulnerable() {
        return servicio.listarVulnerable();
    }

    @GetMapping("/seguro")
    public List<Publicacion> seguro() {
        return servicio.listarSeguro();
    }
}
