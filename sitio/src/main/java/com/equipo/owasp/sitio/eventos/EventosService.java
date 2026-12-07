package com.equipo.owasp.sitio.eventos;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Distribuye los eventos de las demostraciones a las pantallas conectadas (el visualizador)
 * mediante Server-Sent Events. Cada demostración llama a publicar(...) en sus pasos relevantes.
 */
@Service
public class EventosService {

    private final List<SseEmitter> clientes = new CopyOnWriteArrayList<>();

    public SseEmitter suscribir() {
        SseEmitter emisor = new SseEmitter(0L); // Sin tiempo límite de conexión.
        clientes.add(emisor);
        emisor.onCompletion(() -> clientes.remove(emisor));
        emisor.onTimeout(() -> clientes.remove(emisor));
        emisor.onError(e -> clientes.remove(emisor));
        return emisor;
    }

    public void publicar(String paso, String modo, String detalle) {
        Evento evento = new Evento(paso, modo, detalle);
        for (SseEmitter emisor : clientes) {
            try {
                emisor.send(evento);
            } catch (Exception e) {
                clientes.remove(emisor);
            }
        }
    }
}
