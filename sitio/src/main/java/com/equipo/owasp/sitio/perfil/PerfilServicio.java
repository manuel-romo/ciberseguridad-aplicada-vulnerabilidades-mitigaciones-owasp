package com.equipo.owasp.sitio.perfil;

import com.equipo.owasp.sitio.eventos.EventosService;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Foto de perfil desde una URL. El servidor descarga la dirección que indica el usuario.
 * Demuestra SSRF (A01): si no se valida el destino, un atacante puede hacer que el servidor
 * solicite recursos internos a los que el público no debería tener acceso.
 */
@Service
public class PerfilServicio {

    private static final List<String> HOSTS_PERMITIDOS =
            List.of("images.unsplash.com", "picsum.photos", "i.imgur.com");

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final EventosService eventos;
    private final FotoRepositorio fotos;

    public PerfilServicio(EventosService eventos, FotoRepositorio fotos) {
        this.eventos = eventos;
        this.fotos = fotos;
    }

    /** Foto guardada de un usuario (url nula si no tiene). */
    public Map<String, Object> fotoDe(String usuario) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("usuario", usuario);
        r.put("url", fotos.buscar(usuario));
        return r;
    }

    /*
     * Guarda la URL como foto del usuario e indica el resultado en la respuesta ("guardada").
     * Estas comprobaciones no son la defensa contra SSRF. Solo evitan guardar valores que no
     * sirven como imagen, como esquemas distintos de http, URLs demasiado largas o usuarios
     * inexistentes.
     */
    private void guardarFoto(Map<String, Object> r, String usuario, String url) {
        String problema = null;
        if (usuario == null || usuario.isBlank()) {
            problema = "No hay una sesión iniciada.";
        } else if (usuario.length() > 50 || !fotos.existeUsuario(usuario)) {
            problema = "El usuario no existe.";
        } else if (url == null || url.isBlank()) {
            problema = "No se indicó ninguna dirección.";
        } else if (url.length() > 500) {
            problema = "La dirección es demasiado larga.";
        } else {
            try {
                String esquema = URI.create(url).getScheme();
                if (esquema == null || !(esquema.equals("http") || esquema.equals("https"))) {
                    problema = "Solo se puede guardar una dirección http/https.";
                }
            } catch (Exception e) {
                problema = "La dirección no es válida.";
            }
        }
        if (problema == null) {
            try {
                fotos.guardar(usuario, url);
            } catch (Exception e) {
                problema = "No se pudo guardar en la base de datos.";
            }
        }
        r.put("guardada", problema == null);
        if (problema != null) {
            r.put("motivoNoGuardada", problema);
        }
    }

    /*
     * Vulnerabilidad: SSRF. El servidor descarga cualquier URL que recibe, sin revisar a qué
     * host apunta, porque confía en el valor que envía el usuario. Con una dirección como
     * http://localhost:9000/interno/config, el servidor consulta un servicio de su red interna
     * y devuelve su contenido al atacante.
     */
    public Map<String, Object> fotoVulnerable(String url, String usuario) {
        eventos.publicar("HTTP", "vulnerable",
                "POST /api/perfil/foto/vulnerable HTTP/1.1\n" +
                "Host: localhost:8080\n" +
                "Content-Type: application/json\n\n" +
                "{\"url\":\"" + url + "\"}");
        eventos.publicar("FOTO", "vulnerable", url);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("modo", "vulnerable");
        r.put("urlSolicitada", url);
        boolean fuga = false;
        try {
            HttpRequest pet = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> resp = cliente.send(pet, HttpResponse.BodyHandlers.ofString());
            r.put("status", resp.statusCode());
            r.put("contenidoRecibido", resp.body());
            fuga = resp.body() != null && resp.body().contains("CONFIGURACION INTERNA");
            eventos.publicar("FOTO_RESPUESTA", "vulnerable", resp.body());
        } catch (Exception e) {
            r.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
            eventos.publicar("FOTO_RESPUESTA", "vulnerable", "error: " + e.getMessage());
        }
        // Solo se guarda como foto si la descarga funcionó y no devolvió la configuración interna.
        if (!fuga && !r.containsKey("error")) {
            guardarFoto(r, usuario, url);
        }
        return r;
    }

    /*
     * Mitigación: antes de hacer cualquier petición, el servidor valida el esquema, rechaza
     * direcciones internas o privadas y solo acepta dominios de una lista blanca de servicios
     * de imágenes. Si el destino no cumple, la petición nunca sale del servidor.
     */
    public Map<String, Object> fotoSeguro(String url, String usuario) {
        eventos.publicar("HTTP", "seguro",
                "POST /api/perfil/foto/seguro HTTP/1.1\n" +
                "Host: localhost:8080\n" +
                "Content-Type: application/json\n\n" +
                "{\"url\":\"" + url + "\"}");
        eventos.publicar("FOTO", "seguro", url);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("modo", "seguro");
        r.put("urlSolicitada", url);

        String motivo = razonParaBloquear(url);
        if (motivo != null) {
            r.put("permitido", false);
            r.put("motivo", motivo);
            eventos.publicar("FOTO_BLOQUEO", "seguro", motivo);
            return r;
        }

        r.put("permitido", true);
        guardarFoto(r, usuario, url);   // La dirección ya pasó la lista blanca.
        try {
            HttpRequest pet = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> resp = cliente.send(pet, HttpResponse.BodyHandlers.ofString());
            r.put("status", resp.statusCode());
        } catch (Exception e) {
            r.put("nota", "URL permitida, pero no se pudo descargar (quizá sin conexión a internet): "
                    + e.getMessage());
        }
        return r;
    }

    private String razonParaBloquear(String url) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (Exception e) {
            return "URL inválida";
        }
        String esquema = uri.getScheme();
        if (esquema == null || !(esquema.equals("http") || esquema.equals("https"))) {
            return "Solo se permite http/https";
        }
        String host = uri.getHost();
        if (host == null) {
            return "URL sin host";
        }
        String h = host.toLowerCase();
        if (esInterna(h)) {
            return "Dirección interna no permitida (posible SSRF): " + host;
        }
        if (!HOSTS_PERMITIDOS.contains(h)) {
            return "El dominio no está en la lista blanca de imágenes: " + host;
        }
        return null;
    }

    private boolean esInterna(String host) {
        if (host.equals("localhost") || host.equals("127.0.0.1")
                || host.equals("0.0.0.0") || host.equals("::1")) {
            return true;
        }
        if (host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")) {
            return true;
        }
        if (host.startsWith("172.")) {
            String[] partes = host.split("\\.");
            try {
                int segundo = Integer.parseInt(partes[1]);
                if (segundo >= 16 && segundo <= 31) {
                    return true;
                }
            } catch (Exception ignorado) {
            }
        }
        return false;
    }
}
