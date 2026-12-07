# sitio: demostración OWASP (backend y frontend)

Red social de demostración para la materia Ciberseguridad Aplicada, semestre Agosto - Diciembre 2026.
Es el servidor principal (`sitio`), en el puerto **8080**. También sirve el frontend
(carpeta `src/main/resources/static`), por lo que el sitio y la API comparten origen.

## Requisitos
- JDK 21 (IntelliJ puede descargarlo).
- MySQL en ejecución en `localhost:3306`. La base `sitio` se crea sola al arrancar.
- Archivo `.env` en esta carpeta con las credenciales de MySQL (ver `.env.example`).
- Conexión a internet la primera vez, para que Maven descargue las librerías.

## Cómo ejecutarlo
1. En IntelliJ, **Open** y selecciona la carpeta `sitio`.
2. Espera a que Maven termine de importar.
3. Ejecuta `SitioApplication`.
4. Abre http://localhost:8080/

> La demostración de SSRF necesita además el proyecto `servicio-interno` en el puerto 9000,
> y el robo de sesión por XSS se observa en el proyecto `atacante`, en el puerto 9090.
> Cada uno se abre en su propia ventana de IntelliJ.

El visualizador de ataques está en http://localhost:8080/visualizador.html y conviene
abrirlo en una segunda pantalla mientras se usan las demostraciones.

## Vulnerabilidades demostradas
| Código | Vulnerabilidad | Sección | Prueba |
|--------|----------------|---------|--------|
| A05 | Inyección SQL | Acceso (`seguridad`) | `pruebas-paso2.http` |
| A05 | XSS almacenado, reflejado y basado en DOM | Muro (`publicaciones`, `busqueda`) | `pruebas-paso3.http`, páginas `/pruebas/xss-*.html` |
| A01 | SSRF | Perfil (`perfil`) | `pruebas-paso4.http` y `servicio-interno` |
| A10 | Manejo inadecuado de errores | Acceso (`seguridad`) | `pruebas-paso5.http` |

## Pruebas por petición
- Peticiones de API: archivos `pruebas-pasoN.http`, ejecutables desde el cliente HTTP de IntelliJ.
- XSS en páginas sueltas:
  - http://localhost:8080/pruebas/xss-vulnerable.html
  - http://localhost:8080/pruebas/xss-seguro.html

## Usuarios de prueba
| Usuario | Contraseña    | Rol     |
|---------|---------------|---------|
| Admin   | Sup3rS3creta! | admin   |
| Ana     | ana123        | usuario |
| Beto    | beto123       | usuario |
| Carla   | carla123      | usuario |
| Diego   | diego123      | usuario |
| Mariana | mariana123    | usuario |
| Luis    | luis123       | usuario |

MySQL compara sin distinguir mayúsculas, así que `admin` y `Admin` funcionan igual.

> Nota: las contraseñas se guardan en texto plano de forma intencional, para que la
> demostración de inyección SQL sea clara. En un sistema real se almacenarían con un
> algoritmo de hash como bcrypt o Argon2.
