package com.equipo.owasp.sitio.seguridad;

import com.equipo.owasp.sitio.eventos.EventosService;
import com.equipo.owasp.sitio.usuarios.Usuario;
import com.equipo.owasp.sitio.usuarios.UsuarioRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lógica del inicio de sesión. Demuestra inyección SQL (A05) y manejo inadecuado de
 * errores (A10), cada uno con su versión vulnerable y su versión segura.
 */
@Service
public class SeguridadServicio {

    private static final Logger log = LoggerFactory.getLogger(SeguridadServicio.class);

    private final UsuarioRepositorio repo;
    private final EventosService eventos;

    public SeguridadServicio(UsuarioRepositorio repo, EventosService eventos) {
        this.repo = repo;
        this.eventos = eventos;
    }

    public Map<String, Object> loginVulnerable(String usuario, String contrasena) {
        String sql = repo.sqlLoginVulnerable(usuario, contrasena);
        eventos.publicar("HTTP", "vulnerable",
                "POST /api/seguridad/vulnerable/login HTTP/1.1\n" +
                "Host: localhost:8080\n" +
                "Content-Type: application/json\n\n" +
                "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}");
        eventos.publicar("LOGIN", "vulnerable", sql);

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("modo", "vulnerable");
        r.put("consultaEjecutada", sql);
        try {
            List<Usuario> encontrados = repo.loginVulnerable(usuario, contrasena);
            r.put("autenticado", !encontrados.isEmpty());
            if (!encontrados.isEmpty()) {
                r.put("entraComo", encontrados.get(0));
            }
            eventos.publicar("LOGIN_FIN", "vulnerable",
                    encontrados.isEmpty() ? "denegado" : encontrados.get(0).usuario());
        } catch (Exception e) {
            /*
             * Vulnerabilidad: manejo inadecuado de errores (A10). Cuando la inyección rompe
             * la consulta, el servidor devuelve al cliente el detalle técnico de la excepción.
             * Ese detalle revela el framework, la consulta y el motor de base de datos, y le
             * sirve al atacante para ajustar su siguiente intento de inyección (A05).
             */
            String detalle = detalleTecnico(e);
            r.put("autenticado", false);
            r.put("errorSql", detalle);
            eventos.publicar("ERROR", "vulnerable", detalle);
        }
        return r;
    }

    public Map<String, Object> loginSeguro(String usuario, String contrasena) {
        eventos.publicar("HTTP", "seguro",
                "POST /api/seguridad/seguro/login HTTP/1.1\n" +
                "Host: localhost:8080\n" +
                "Content-Type: application/json\n\n" +
                "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}");
        eventos.publicar("LOGIN", "seguro",
                "SELECT * FROM usuarios WHERE usuario = ? AND contrasena = ?");

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("modo", "seguro");
        r.put("consultaEjecutada", "SELECT * FROM usuarios WHERE usuario = ? AND contrasena = ?");
        r.put("parametros", List.of(String.valueOf(usuario), String.valueOf(contrasena)));
        try {
            List<Usuario> encontrados = repo.loginSeguro(usuario, contrasena);
            r.put("autenticado", !encontrados.isEmpty());
            if (!encontrados.isEmpty()) {
                Usuario u = encontrados.get(0);
                r.put("entraComo", u);
                // El controlador usa este valor para crear la cookie HttpOnly y lo retira de
                // la respuesta, de modo que el token nunca queda al alcance de JavaScript.
                r.put("tokenCookie", generarToken(u));
            }
            eventos.publicar("LOGIN_FIN", "seguro",
                    encontrados.isEmpty() ? "denegado" : encontrados.get(0).usuario());
        } catch (Exception e) {
            /*
             * Mitigación: el usuario recibe solo un mensaje genérico y un código de referencia.
             * El detalle técnico se registra en el log del servidor, donde únicamente lo ve
             * el equipo responsable.
             */
            log.error("Error en el inicio de sesión seguro (código ERR-500)", e);
            r.put("autenticado", false);
            r.put("error", "Ocurrió un error. Intenta más tarde.");
            r.put("codigo", "ERR-500");
            eventos.publicar("ERROR", "seguro", "Mensaje genérico al usuario; el detalle quedó en el log del servidor.");
        }
        return r;
    }

    // Arma el texto técnico que se devuelve en la versión vulnerable: excepción, consulta y causa.
    private String detalleTecnico(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.getClass().getName()).append(": ").append(e.getMessage());
        Throwable causa = e.getCause();
        if (causa != null) {
            sb.append("\nCausa: ").append(causa.getClass().getName()).append(": ").append(causa.getMessage());
        }
        return sb.toString();
    }

    /*
     * Token con la estructura de un JWT (cabecera.cuerpo.firma). El cuerpo va codificado en
     * Base64, no cifrado, igual que en un JWT real. La firma es un valor aleatorio, ya que la
     * demostración no valida tokens en el servidor.
     */
    private String generarToken(Usuario u) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String cab = enc.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String cuerpoJson = "{\"sub\":\"" + u.usuario() + "\",\"nombre\":\"" + u.nombre() + "\",\"rol\":\"" + u.rol() + "\"}";
        String cuerpo = enc.encodeToString(cuerpoJson.getBytes(StandardCharsets.UTF_8));
        String firma = enc.encodeToString(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        return cab + "." + cuerpo + "." + firma;
    }
}
