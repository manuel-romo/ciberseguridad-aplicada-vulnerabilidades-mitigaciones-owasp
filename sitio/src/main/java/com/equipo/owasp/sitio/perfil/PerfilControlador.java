package com.equipo.owasp.sitio.perfil;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints de la foto de perfil desde una URL.
 * - POST /api/perfil/foto/vulnerable: descarga cualquier URL, sin validar el destino (SSRF).
 * - POST /api/perfil/foto/seguro: valida el destino antes de descargarlo.
 * - GET /api/perfil/foto/{usuario}: devuelve la foto guardada del usuario (url nula si no tiene).
 * Los dos POST guardan la foto del usuario cuando la dirección es aceptada.
 */
@RestController
@RequestMapping("/api/perfil/foto")
public class PerfilControlador {

    private final PerfilServicio servicio;

    public PerfilControlador(PerfilServicio servicio) {
        this.servicio = servicio;
    }

    public record FotoReq(String url, String usuario) {}

    @PostMapping("/vulnerable")
    public Map<String, Object> vulnerable(@RequestBody FotoReq req) {
        return servicio.fotoVulnerable(req.url(), req.usuario());
    }

    @PostMapping("/seguro")
    public Map<String, Object> seguro(@RequestBody FotoReq req) {
        return servicio.fotoSeguro(req.url(), req.usuario());
    }

    @GetMapping("/{usuario}")
    public Map<String, Object> fotoDe(@PathVariable String usuario) {
        return servicio.fotoDe(usuario);
    }
}
