package com.equipo.owasp.sitio.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de CORS.
 *
 * El frontend lo sirve este mismo servidor Spring Boot, por lo que el sitio y la API
 * comparten origen y no es necesario habilitar CORS. Al no registrar reglas, el navegador
 * solo permite peticiones del propio sitio y bloquea las de otros orígenes. Así se evita
 * la mala práctica de abrir CORS con el comodín "*".
 */
@Configuration
public class ConfiguracionCors implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        // Sin reglas: se mantiene la política de mismo origen del navegador.
    }
}
