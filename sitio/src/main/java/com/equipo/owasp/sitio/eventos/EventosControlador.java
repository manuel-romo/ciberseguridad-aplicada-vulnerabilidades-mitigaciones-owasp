package com.equipo.owasp.sitio.eventos;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Punto de conexión del visualizador. Entrega los eventos de las demostraciones en
 * tiempo real mediante Server-Sent Events.
 */
@RestController
@RequestMapping("/api/eventos")
public class EventosControlador {

    private final EventosService eventos;

    public EventosControlador(EventosService eventos) {
        this.eventos = eventos;
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter suscribir() {
        return eventos.suscribir();
    }
}
