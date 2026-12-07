package com.equipo.owasp.sitio.usuarios;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla "usuarios".
 * Contiene la consulta vulnerable y la consulta segura del inicio de sesión, para compararlas.
 */
@Repository
public class UsuarioRepositorio {

    private final JdbcTemplate jdbc;

    public UsuarioRepositorio(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Usuario> MAPA = (rs, fila) -> new Usuario(
            rs.getInt("id"),
            rs.getString("usuario"),
            rs.getString("nombre"),
            rs.getString("rol")
    );

    public int contar() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class);
        return total == null ? 0 : total;
    }

    // ---------- Versión vulnerable ----------

    /*
     * Vulnerabilidad: inyección SQL. La consulta se construye concatenando el texto que
     * escribió el usuario, por lo que ese texto pasa a formar parte del código SQL. Una
     * entrada como ' OR '1'='1 cambia la condición y permite entrar sin la contraseña.
     */
    public String sqlLoginVulnerable(String usuario, String contrasena) {
        return "SELECT * FROM usuarios WHERE usuario = '" + usuario
                + "' AND contrasena = '" + contrasena + "'";
    }

    public List<Usuario> loginVulnerable(String usuario, String contrasena) {
        return jdbc.query(sqlLoginVulnerable(usuario, contrasena), MAPA);
    }

    // ---------- Versión segura ----------

    /*
     * Mitigación: consulta parametrizada. Los valores se envían como parámetros (?), y la
     * base de datos los trata siempre como datos, nunca como código SQL. La misma entrada
     * maliciosa se compara como texto literal y no altera la consulta.
     */
    public List<Usuario> loginSeguro(String usuario, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contrasena = ?";
        return jdbc.query(sql, MAPA, usuario, contrasena);
    }
}
