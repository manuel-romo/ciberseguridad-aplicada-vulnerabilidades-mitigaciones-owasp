package com.equipo.owasp.sitio.seguridad;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

/**
 * Endpoints del inicio de sesión, con una ruta vulnerable y una segura.
 * En la ruta segura la sesión se entrega en una cookie HttpOnly, que JavaScript no puede
 * leer, para que un XSS no pueda robar el token.
 */
@RestController
@RequestMapping("/api/seguridad")
public class SeguridadControlador {

    private final SeguridadServicio servicio;

    public SeguridadControlador(SeguridadServicio servicio) {
        this.servicio = servicio;
    }

    public record LoginReq(String usuario, String contrasena) {}

    @PostMapping("/vulnerable/login")
    public Map<String, Object> loginVulnerable(@RequestBody LoginReq req) {
        return servicio.loginVulnerable(req.usuario(), req.contrasena());
    }

    @PostMapping("/seguro/login")
    public Map<String, Object> loginSeguro(@RequestBody LoginReq req, HttpServletResponse resp) {
        Map<String, Object> r = servicio.loginSeguro(req.usuario(), req.contrasena());
        // Mitigación: el token no viaja en el cuerpo de la respuesta, sino en una cookie
        // HttpOnly, de modo que ningún script de la página puede leerlo.
        Object token = r.remove("tokenCookie");
        if (token != null) {
            ResponseCookie cookie = ResponseCookie.from("sesion", token.toString())
                    .httpOnly(true)          // JavaScript no puede leer la cookie.
                    .path("/")
                    .sameSite("Lax")         // No se envía en peticiones iniciadas por otros sitios, lo que ayuda contra CSRF.
                    .maxAge(Duration.ofHours(2))
                    .build();
            resp.addHeader("Set-Cookie", cookie.toString());
        }
        return r;
    }

    // Cierra la sesión segura. La cookie HttpOnly solo puede borrarla el servidor.
    @PostMapping("/salir")
    public Map<String, Object> salir(HttpServletResponse resp) {
        ResponseCookie borrar = ResponseCookie.from("sesion", "")
                .httpOnly(true).path("/").sameSite("Lax").maxAge(0).build();
        resp.addHeader("Set-Cookie", borrar.toString());
        return Map.of("ok", true);
    }
}
