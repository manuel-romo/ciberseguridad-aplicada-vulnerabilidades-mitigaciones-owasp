package com.equipo.owasp.sitio.busqueda;

import com.equipo.owasp.sitio.eventos.EventosService;
import com.equipo.owasp.sitio.publicaciones.Publicacion;
import com.equipo.owasp.sitio.publicaciones.PublicacionRepositorio;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Buscador de comentarios del muro. Demuestra XSS reflejado (A05).
 *
 * El término de búsqueda viaja en la URL (?q=...). El servidor busca los comentarios que
 * coinciden y además devuelve el término dentro de la respuesta, en el campo "cabecera".
 * No se guarda nada en la base de datos: el ataque viaja en un enlace manipulado que la
 * víctima abre.
 */
@RestController
@RequestMapping("/api/buscar")
public class BusquedaControlador {

    private final EventosService eventos;
    private final PublicacionRepositorio repo;

    public BusquedaControlador(EventosService eventos, PublicacionRepositorio repo) {
        this.eventos = eventos;
        this.repo = repo;
    }

    // Comentarios cuyo autor o contenido contiene el término, sin distinguir mayúsculas.
    private List<Publicacion> coincidencias(String q) {
        String aguja = q == null ? "" : q.toLowerCase();
        List<Publicacion> out = new ArrayList<>();
        for (Publicacion p : repo.listar()) {
            String autor = p.autor() == null ? "" : p.autor();
            String contenido = p.contenido() == null ? "" : p.contenido();
            String texto = (autor + " " + contenido).toLowerCase();
            if (aguja.isBlank() || texto.contains(aguja)) {
                out.add(p);
            }
        }
        return out;
    }

    /*
     * Vulnerabilidad: XSS reflejado. El término recibido se devuelve en la cabecera sin
     * escapar, porque se concatena directamente al texto de respuesta. El navegador lo
     * inserta con innerHTML y ejecuta cualquier etiqueta o script que contenga.
     */
    @GetMapping("/vulnerable")
    public Map<String, Object> vulnerable(@RequestParam(defaultValue = "") String q) {
        eventos.publicar("HTTP", "vulnerable",
                "GET /api/buscar/vulnerable?q=" + q + " HTTP/1.1\nHost: localhost:8080");
        eventos.publicar("REFLEJADO", "vulnerable", q);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("cabecera", "Resultados para: " + q);
        r.put("resultados", coincidencias(q));
        return r;
    }

    /*
     * Mitigación: el término se escapa con HtmlUtils.htmlEscape antes de devolverlo, de modo
     * que los caracteres especiales llegan como texto. La búsqueda se hace sobre el texto
     * original para encontrar coincidencias, pero los comentarios devueltos también van
     * escapados.
     */
    @GetMapping("/seguro")
    public Map<String, Object> seguro(@RequestParam(defaultValue = "") String q) {
        String limpio = HtmlUtils.htmlEscape(q);
        eventos.publicar("HTTP", "seguro",
                "GET /api/buscar/seguro?q=" + q + " HTTP/1.1\nHost: localhost:8080");
        eventos.publicar("REFLEJADO", "seguro", limpio);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("cabecera", "Resultados para: " + limpio);
        List<Publicacion> escapados = coincidencias(q).stream()
                .map(Publicacion::escapada)
                .toList();
        r.put("resultados", escapados);
        return r;
    }
}
