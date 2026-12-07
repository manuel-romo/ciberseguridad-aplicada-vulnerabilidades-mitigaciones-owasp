package com.equipo.owasp.sitio.publicaciones;

import org.springframework.web.util.HtmlUtils;

/** Comentario del muro. El campo foto es la URL de la foto de perfil del autor, o null si no tiene. */
public record Publicacion(int id, String autor, String contenido, String creado, String foto) {

    /** Copia del comentario con el autor y el contenido escapados para mostrarse como texto. */
    public Publicacion escapada() {
        return new Publicacion(id, escapar(autor), escapar(contenido), creado, foto);
    }

    private static String escapar(String texto) {
        return texto == null ? null : HtmlUtils.htmlEscape(texto);
    }
}
