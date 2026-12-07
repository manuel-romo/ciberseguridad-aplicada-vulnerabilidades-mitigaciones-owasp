package com.equipo.owasp.sitio.publicaciones;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Guarda y lee los comentarios del muro.
 * El guardado usa parámetros (?), por lo que no hay inyección SQL en este punto. El XSS no
 * depende de cómo se guarda el comentario, sino de cómo se muestra después, y eso se decide
 * en el servicio.
 */
@Repository
public class PublicacionRepositorio {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Publicacion> MAPA = (rs, fila) -> new Publicacion(
            rs.getInt("id"),
            rs.getString("autor"),
            rs.getString("contenido"),
            rs.getString("creado"),
            rs.getString("foto")
    );

    public PublicacionRepositorio(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void guardar(String autor, String contenido) {
        jdbc.update("INSERT INTO publicaciones (autor, contenido) VALUES (?, ?)", autor, contenido);
    }

    public List<Publicacion> listar() {
        return jdbc.query(
                "SELECT p.id, p.autor, p.contenido, p.creado, f.url AS foto " +
                "FROM publicaciones p LEFT JOIN fotos_perfil f ON f.usuario = p.autor " +
                "ORDER BY p.id", MAPA);
    }
}
