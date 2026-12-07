package com.equipo.owasp.sitio.usuarios;

/**
 * Usuario tal como se devuelve al cliente, sin la contraseña.
 */
public record Usuario(int id, String usuario, String nombre, String rol) {}
