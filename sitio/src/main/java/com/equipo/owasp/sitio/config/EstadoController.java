package com.equipo.owasp.sitio.config;

import com.equipo.owasp.sitio.usuarios.UsuarioRepositorio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint de diagnóstico. Confirma que el servidor está activo y que puede leer
 * la base de datos.
 */
@RestController
@RequestMapping("/api")
public class EstadoController {

    private final UsuarioRepositorio usuarios;

    public EstadoController(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        return Map.of(
                "estado", "ok",
                "usuarios", usuarios.contar()
        );
    }
}
