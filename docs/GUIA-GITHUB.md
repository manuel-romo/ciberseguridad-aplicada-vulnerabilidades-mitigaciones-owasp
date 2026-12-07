# Documentación: cómo se subió el proyecto a GitHub y se hardenizó

Este documento registra lo que se hizo para publicar el proyecto en GitHub y aplicar
la hardenización pedida: Dependabot, protección de la rama `main` contra commits
directos, reparto del trabajo entre los cuatro integrantes con al menos un commit cada
uno, documentación del repositorio y publicación del contenido estático en GitHub Pages.

## 1. Creación del repositorio y primera subida

Se creó el repositorio en GitHub y se subió el proyecto desde la carpeta local:

```bash
git init
git add .
git commit -m "Proyecto base de demostracion OWASP"
git branch -M main
git remote add origin https://github.com/manuel-romo/ciberseguridad-aplicada-vulnerabilidades-mitigaciones-owasp
git push -u origin main
```

Antes del commit se verificó que `sitio/.env`, con la contraseña real, no se subiera.
Queda fuera por `.gitignore`. Solo se versionó `sitio/.env.example`.

## 2. Reparto del trabajo entre los cuatro integrantes

Como la rama `main` exige pull request, cada integrante trabajó en su propia rama y
abrió un PR. Así quedó al menos un commit por persona y, a la vez, se comprobó que el
push directo a `main` estaba bloqueado.

| Integrante | Tarea | Rama |
|------------|-------|------|
| Alejandro Valdez Hermosillo | Documentación del repositorio (`README.md`) | `docs/readme` |
| Camila Zubía Higuera | Dependabot (`.github/dependabot.yml`) | `hardening/dependabot` |
| Yuri Germán García López | Flujo de GitHub Pages (`.github/workflows/pages.yml`) | `deploy/pages` |
| Manuel Romo López | Gestión de secretos, esta documentación y actualización del flujo de Pages | `docs/guia-github`, `fix/pages-acciones` |

Cada integrante, desde su propia cuenta de GitHub:

```bash
git checkout -b <rama>
git add <archivos>
git commit -m "<mensaje>"
git push -u origin <rama>
```

Luego abrió el pull request, otro integrante lo aprobó y se fusionó. Cada quien
commiteó desde su propia cuenta, de modo que la autoría es real.

## 3. Protección de la rama `main`

En **Settings → Branches**, con el patrón de rama `main`, se activaron:

- Require a pull request before merging.
- Require approvals, mínimo 1.
- Dismiss stale pull request approvals when new commits are pushed.
- Do not allow bypassing the above settings, para que la regla aplique también a
  administradores.

Se dejaron desactivadas Allow force pushes y Allow deletions, por lo que no se puede
reescribir el historial de `main` ni borrar la rama.

Con esto, un `git push` directo a `main` lo rechaza el servidor.

## 4. Dependabot

Se agregó `.github/dependabot.yml`, que cubre los tres módulos Maven y las acciones de
GitHub, con revisión semanal. Además, en **Settings → Advanced Security**, se activaron:

- Dependency graph.
- Dependabot alerts.
- Dependabot security updates.

Dependabot abre pull requests cuando encuentra dependencias con vulnerabilidades. Cubre
OWASP A06, componentes vulnerables y desactualizados.

## 5. Publicación del contenido estático en GitHub Pages

El frontend vive en `sitio/src/main/resources/static`. Se agregó el flujo
`.github/workflows/pages.yml` y, en **Settings → Pages**, se eligió como Source
**GitHub Actions**. El flujo tiene dos trabajos: `build` empaqueta la carpeta estática
y `deploy` la publica. Usa permisos mínimos y versiones actuales de las acciones
oficiales de GitHub. Con cada merge a `main`, el sitio se publica en
`https://manuel-romo.github.io/ciberseguridad-aplicada-vulnerabilidades-mitigaciones-owasp/`.

GitHub Pages solo sirve archivos estáticos, así que las páginas informativas funcionan,
pero las demostraciones que dependen del backend (acceso, visualizador en tiempo real,
panel atacante, SSRF) no, porque en Pages no hay servidor Java ni base de datos. Esas
se ejecutan en local con los tres módulos y MySQL.

## 6. Gestión de secretos

- Las credenciales viven en variables de entorno, no en el repositorio.
  `application.properties` usa referencias como `${DB_PASSWORD}`, sin valores reales
  por defecto.
- `.gitignore` excluye `.env`, cualquier `*.env`, las carpetas `target/` y los archivos
  de IDE. Solo se versiona `.env.example`.
- `.env.example` documenta las variables requeridas sin exponer valores reales.

> Si una credencial llegó a subirse al historial, borrar el archivo no basta. La
> credencial se considera comprometida y debe rotarse, además de purgar el historial.
