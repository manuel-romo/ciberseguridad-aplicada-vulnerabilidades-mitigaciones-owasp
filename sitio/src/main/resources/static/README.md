# Frontend del sitio

Parte visual de la demostración, en HTML, CSS y JavaScript sin frameworks.
La sirve el mismo servidor `sitio` (Spring Boot, puerto 8080), por lo que basta con
ejecutar `SitioApplication` y abrir http://localhost:8080/.

## Servidores necesarios
- `sitio` (8080), siempre.
- `servicio-interno` (9000), para la demostración de SSRF.
- `atacante` (9090), para ver el token robado por el XSS.

## Contenido
- Páginas informativas: OWASP, Top 10, tríada CID, perspectiva del atacante, IA, casos reales, mitos y tecnologías.
- `demostraciones.html`: Acceso (inyección SQL y manejo de errores), Muro (XSS) y Perfil (SSRF).
  El interruptor Vulnerable / Seguro del encabezado aplica a todo el sitio.
- `visualizador.html`: animación de cada ataque, en vivo o con flujos grabados.
