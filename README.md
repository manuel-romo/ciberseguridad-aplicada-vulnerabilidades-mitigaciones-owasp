# Ciberseguridad Aplicada: Vulnerabilidades y Mitigaciones OWASP

Proyecto de demostración para la materia **Ciberseguridad Aplicada** (semestre Agosto - Diciembre 2026).
Consiste en una red social de prueba que contiene vulnerabilidades reales del
[OWASP Top 10](https://owasp.org/www-project-top-ten/) y, para cada una, su versión mitigada.
Un interruptor **Vulnerable / Seguro** permite comparar en vivo el comportamiento de ambas versiones.

> **Advertencia:** este código es intencionalmente inseguro. Úsalo solo en un entorno local
> con fines educativos y nunca lo expongas a internet.

## Contenido

- [Arquitectura](#arquitectura)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Vulnerabilidades demostradas](#vulnerabilidades-demostradas)
- [Requisitos](#requisitos)
- [Cómo ejecutarlo](#cómo-ejecutarlo)
- [GitHub Pages](#github-pages)
- [Seguridad del repositorio](#seguridad-del-repositorio)
- [Flujo de trabajo con Git](#flujo-de-trabajo-con-git)

## Arquitectura

El proyecto está formado por tres aplicaciones Spring Boot independientes, cada una en su propio puerto:

| Módulo | Puerto | Rol |
|--------|--------|-----|
| [`sitio`](sitio/README.md) | 8080 | Servidor principal: API REST y frontend (HTML, CSS y JS sin frameworks). Usa MySQL. |
| [`servicio-interno`](servicio-interno/README.md) | 9000 | Simula un servicio interno con configuración sensible. Es el objetivo del ataque SSRF. |
| [`atacante`](atacante/README.md) | 9090 | Simula la infraestructura del adversario. Recibe y muestra los tokens robados por XSS. |

```
            ┌──────────────────────┐
 Navegador ─┤  sitio  :8080        ├── MySQL :3306
 (víctima)  │  API + frontend      │
            └──────┬──────────┬────┘
                   │ SSRF     │ XSS (token robado)
                   ▼          ▼
     servicio-interno :9000   atacante :9090
```

## Estructura del repositorio

```
.
├── .github/
│   ├── dependabot.yml          # Revisión automática de dependencias
│   └── workflows/pages.yml     # Publicación del contenido estático en GitHub Pages
├── sitio/                      # Servidor principal (backend + frontend)
│   ├── .env.example            # Plantilla de credenciales de MySQL
│   └── src/main/
│       ├── java/.../sitio/     # Controladores y servicios por sección
│       │   ├── seguridad/      # Acceso: inyección SQL y manejo de errores
│       │   ├── publicaciones/  # Muro: XSS almacenado
│       │   ├── busqueda/       # Muro: XSS reflejado
│       │   ├── perfil/         # Perfil: SSRF
│       │   ├── eventos/        # Eventos para el visualizador de ataques
│       │   └── config/         # CORS y estado del modo Vulnerable / Seguro
│       └── resources/
│           ├── schema.sql      # Estructura de la base de datos
│           ├── data.sql        # Datos y usuarios de prueba
│           └── static/         # Frontend (páginas informativas y demostraciones)
├── servicio-interno/           # Objetivo del ataque SSRF
└── atacante/                   # Panel de captura de sesiones robadas
```

## Vulnerabilidades demostradas

| Código OWASP 2025 | Vulnerabilidad | Sección del sitio | Módulos involucrados |
|-------------------|----------------|-------------------|----------------------|
| A05 | Inyección SQL | Acceso | `sitio` |
| A05 | XSS almacenado, reflejado y basado en DOM | Muro | `sitio`, `atacante` |
| A01 | Server-Side Request Forgery (SSRF) | Perfil | `sitio`, `servicio-interno` |
| A10 | Manejo inadecuado de errores | Acceso | `sitio` |

Además, el sitio incluye páginas informativas sobre OWASP, el Top 10, la tríada CID,
la perspectiva del atacante, IA aplicada a la seguridad, casos reales, mitos y las tecnologías utilizadas.
El **visualizador de ataques** (`/visualizador.html`) anima cada ataque en vivo o a partir de flujos grabados.

## Requisitos

- **JDK 21**
- **Maven** (incluido en IntelliJ IDEA o NetBeans)
- **MySQL** en ejecución en `localhost:3306` (la base `sitio` se crea automáticamente)
- Conexión a internet la primera vez, para descargar las dependencias

Tecnologías principales: Spring Boot 3.3, Spring JDBC, MySQL Connector/J y spring-dotenv.

## Cómo ejecutarlo

1. Clona el repositorio:

   ```bash
   git clone https://github.com/manuel-romo/ciberseguridad-aplicada-vulnerabilidades-mitigaciones-owasp.git
   ```

2. Configura las credenciales de MySQL copiando la plantilla y editando sus valores:

   ```bash
   cp sitio/.env.example sitio/.env
   ```

   El archivo `.env` está en `.gitignore` y nunca debe subirse al repositorio.

3. Abre cada módulo en su propia ventana del IDE y ejecuta su clase principal:

   | Módulo | Clase principal | URL |
   |--------|-----------------|-----|
   | `sitio` | `SitioApplication` | http://localhost:8080/ |
   | `servicio-interno` | `InternoApplication` | http://localhost:9000/interno/config |
   | `atacante` | `AtacanteApplication` | http://localhost:9090/ |

   También puede hacerse desde la terminal, dentro de cada carpeta:

   ```bash
   mvn spring-boot:run
   ```

4. Abre http://localhost:8080/ y entra a **Demostraciones**. Se recomienda abrir el
   visualizador (http://localhost:8080/visualizador.html) en una segunda pantalla.

`sitio` es el único módulo obligatorio. `servicio-interno` solo se necesita para la demostración
de SSRF y `atacante` para observar el robo de sesión por XSS.

Los usuarios de prueba y los detalles de cada demostración están en [`sitio/README.md`](sitio/README.md).

## GitHub Pages

El flujo [`pages.yml`](.github/workflows/pages.yml) publica el contenido de
`sitio/src/main/resources/static` en GitHub Pages en cada push a `main`.
En la versión publicada funcionan las páginas informativas; las demostraciones necesitan
el backend y MySQL, por lo que deben ejecutarse localmente.

## Seguridad del repositorio

- **Dependabot** ([`dependabot.yml`](.github/dependabot.yml)) revisa semanalmente las dependencias Maven
  de los tres módulos y las acciones de GitHub, y abre pull requests con las actualizaciones
  (relacionado con OWASP A03:2025, fallas en la cadena de suministro de software, antes A06:2021).
- Las credenciales se leen de variables de entorno o de `.env`, nunca del código fuente.
- Las carpetas de compilación (`target/`) y de configuración del IDE están excluidas en `.gitignore`.

## Flujo de trabajo con Git

- `main` contiene la versión estable; no se hacen commits directos sobre ella.
- Cada cambio se trabaja en una rama con prefijo según su propósito
  (`docs/`, `deploy/`, `hardening/`, `fix/`) y se integra mediante pull request.
