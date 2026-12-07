package com.equipo.owasp.sitio.publicaciones;

import com.equipo.owasp.sitio.eventos.EventosService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica del muro de comentarios. Demuestra XSS almacenado (A05).
 */
@Service
public class PublicacionesServicio {

    private final PublicacionRepositorio repo;
    private final EventosService eventos;

    public PublicacionesServicio(PublicacionRepositorio repo, EventosService eventos) {
        this.repo = repo;
        this.eventos = eventos;
    }

    public void publicar(String autor, String contenido) {
        eventos.publicar("HTTP", "-",
                "POST /api/publicaciones HTTP/1.1\n" +
                "Host: localhost:8080\n" +
                "Content-Type: application/json\n\n" +
                "{\"autor\":\"" + autor + "\",\"contenido\":\"" + contenido + "\"}");
        eventos.publicar("MURO_GUARDA", "-", contenido);
        repo.guardar(autor, contenido);
    }

    /*
     * Vulnerabilidad: XSS almacenado. Los comentarios se devuelven exactamente como se
     * guardaron, porque no se escapan antes de enviarlos al navegador. Si un comentario
     * contiene HTML o JavaScript, se ejecuta en el navegador de cada persona que abre el muro.
     */
    public List<Publicacion> listarVulnerable() {
        List<Publicacion> lista = repo.listar();
        if (!lista.isEmpty()) {
            eventos.publicar("HTTP", "vulnerable", "GET /api/publicaciones/vulnerable HTTP/1.1\nHost: localhost:8080");
            eventos.publicar("MURO_RENDER", "vulnerable", lista.get(lista.size() - 1).contenido());
        }
        return lista;
    }

    /*
     * Mitigación: el autor y el contenido se escapan con HtmlUtils.htmlEscape antes de
     * enviarse. Los caracteres especiales como < y > llegan convertidos en entidades, y el
     * navegador los muestra como texto en lugar de ejecutarlos.
     */
    public List<Publicacion> listarSeguro() {
        List<Publicacion> escapados = repo.listar().stream()
                .map(Publicacion::escapada)
                .toList();
        if (!escapados.isEmpty()) {
            eventos.publicar("HTTP", "seguro", "GET /api/publicaciones/seguro HTTP/1.1\nHost: localhost:8080");
            eventos.publicar("MURO_RENDER", "seguro", escapados.get(escapados.size() - 1).contenido());
        }
        return escapados;
    }
}
