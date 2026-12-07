# servicio-interno

Servidor que simula un servicio **interno** (puerto **9000**).
Guarda configuración sensible que, en teoría, solo debería verse desde dentro
de la red. Es el objetivo del ataque SSRF de la demostración de Perfil.

## Cómo ejecutarlo
1. En IntelliJ, **Open** y selecciona la carpeta `servicio-interno`
   (en una ventana aparte de `sitio`).
2. Espera a que Maven termine de importar.
3. Ejecuta `InternoApplication`.

Para la demostración de SSRF deben estar corriendo **los dos servidores**: `sitio` (8080) y
`servicio-interno` (9000).

Contenido que expone: http://localhost:9000/interno/config
