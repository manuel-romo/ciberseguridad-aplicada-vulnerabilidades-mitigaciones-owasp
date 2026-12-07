package com.equipo.owasp.interno;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Servicio interno de la demostración. En un sistema real solo sería accesible desde la
 * red privada (por otros servidores), nunca desde internet. Expone configuración sensible
 * y es el destino al que llega el ataque SSRF desde el sitio principal.
 * Los valores son ficticios y existen solo para la demostración.
 */
@RestController
public class InternoControlador {

    @GetMapping("/interno/config")
    public Map<String, Object> config() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("aviso", "CONFIGURACION INTERNA - no deberia ser accesible desde fuera");
        datos.put("db_usuario", "root");
        datos.put("db_password", "R00t-Pr0d-2026!");
        datos.put("api_key_pagos", "sk_live_9f8a7b6c5d4e3f2a1b0c");
        datos.put("aws_secret", "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY");
        return datos;
    }
}
