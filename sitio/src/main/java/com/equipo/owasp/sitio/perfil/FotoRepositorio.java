package com.equipo.owasp.sitio.perfil;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Guarda la foto de perfil de cada usuario (solo la URL) en la tabla "fotos_perfil".
 * Esa tabla no se recrea al arrancar, por lo que la foto se conserva entre reinicios.
 */
@Repository
public class FotoRepositorio {

    private final JdbcTemplate jdbc;

    public FotoRepositorio(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Devuelve la URL guardada del usuario, o null si no tiene foto. */
    public String buscar(String usuario) {
        List<String> r = jdbc.queryForList(
                "SELECT url FROM fotos_perfil WHERE usuario = ?", String.class, usuario);
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean existeUsuario(String usuario) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuarios WHERE usuario = ?", Integer.class, usuario);
        return n != null && n > 0;
    }

    /** Crea o reemplaza la foto del usuario. */
    public void guardar(String usuario, String url) {
        if (buscar(usuario) != null) {
            jdbc.update("UPDATE fotos_perfil SET url = ? WHERE usuario = ?", url, usuario);
        } else {
            jdbc.update("INSERT INTO fotos_perfil (usuario, url) VALUES (?, ?)", usuario, url);
        }
    }
}
