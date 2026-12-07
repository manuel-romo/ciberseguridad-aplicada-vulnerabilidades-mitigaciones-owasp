// Sesión global del sitio.
// Todo el sitio forma parte de la aplicación atacada, no solo la página de demostraciones.
// Por eso la sesión se administra en un solo lugar y se muestra en el encabezado de todas
// las páginas. La inyección SQL crea una sesión real y el XSS roba el token de la sesión
// que esté activa en ese momento.
(function () {
  const CLAVE_TOKEN = 'token';          // Modo vulnerable: el token se guarda en localStorage.
  const CLAVE_SEGURO = 'sesion_segura'; // Modo seguro: solo datos para mostrar; el token va en una cookie HttpOnly.
  const PAGINA_LOGIN = 'demostraciones.html'; // Página que contiene el formulario de Acceso.

  // Codificación base64url con soporte para acentos y caracteres especiales.
  function aB64url(obj) {
    return btoa(unescape(encodeURIComponent(JSON.stringify(obj))))
      .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }
  function deB64url(txt) {
    txt = txt.replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(decodeURIComponent(escape(atob(txt))));
  }
  // Lee el cuerpo de un token. Devuelve null si el valor no tiene forma de JWT, para que un
  // token mal formado no impida leer la sesión segura.
  function leerToken(t) {
    try { return deB64url(String(t).split('.')[1] || ''); } catch (e) { return null; }
  }

  // Genera un token con la misma estructura que un JWT: cabecera.cuerpo.firma.
  // El cuerpo es legible, igual que en un JWT real, que tampoco se cifra. Quien lo roba
  // puede decodificarlo y ver a quién pertenece la sesión.
  function generarToken(u) {
    const cabecera = aB64url({ alg: 'HS256', typ: 'JWT' });
    const cuerpo = aB64url({
      sub: u.usuario, nombre: u.nombre, rol: u.rol,
      iat: Math.floor(Date.now() / 1000)
    });
    const firma = (Math.random().toString(36) + Math.random().toString(36)).replace(/[^a-z0-9]/g, '').slice(0, 24);
    return cabecera + '.' + cuerpo + '.' + firma;
  }

  // ---- Foto de perfil ----
  // La fuente principal es el servidor (tabla fotos_perfil). Aquí solo se guarda una copia
  // local de la URL por usuario, para pintar el encabezado sin esperar a la red.
  const PREFIJO_FOTO = 'foto:';
  function fotoGuardada(usuario) {
    try { return localStorage.getItem(PREFIJO_FOTO + usuario) || null; } catch (e) { return null; }
  }

  const Sesion = {
    /*
     * Vulnerabilidad: la sesión se obtiene del token guardado en localStorage, como en un
     * sitio que almacena el JWT en el navegador. Cualquier script de la página puede leer
     * ese token, y quien lo tenga obtiene la sesión, porque no hay otra verificación.
     * Basta con colocar un token robado desde la consola y recargar la página.
     */
    actual() {
      try {
        const t = localStorage.getItem(CLAVE_TOKEN);
        if (t) {
          const d = leerToken(t);
          if (d && d.sub) return { usuario: d.sub, nombre: d.nombre, rol: d.rol, token: t };
        }
        // Modo seguro: el token está en una cookie HttpOnly que JavaScript no puede leer.
        // Aquí solo se guardan datos para mostrar en el encabezado, sin el token.
        const s = localStorage.getItem(CLAVE_SEGURO);
        if (s) return JSON.parse(s);
        return null;
      } catch (e) { return null; }
    },
    // Login vulnerable: guarda el token en localStorage, donde el XSS puede leerlo.
    iniciar(u) {
      localStorage.setItem(CLAVE_TOKEN, generarToken(u));
      this.pintar();
      this.cargarFoto();
      return this.actual();
    },
    // Login seguro: el servidor ya entregó el token en una cookie HttpOnly. Aquí solo se
    // guardan nombre y rol para mostrarlos; no queda ningún token que un XSS pueda leer.
    iniciarSeguro(u) {
      localStorage.removeItem(CLAVE_TOKEN);
      localStorage.setItem(CLAVE_SEGURO, JSON.stringify({ usuario: u.usuario, nombre: u.nombre, rol: u.rol }));
      this.pintar();
      this.cargarFoto();
      return this.actual();
    },
    cerrar() {
      localStorage.removeItem(CLAVE_TOKEN);
      if (localStorage.getItem(CLAVE_SEGURO)) {
        // La cookie HttpOnly solo puede borrarla el servidor.
        fetch('/api/seguridad/salir', { method: 'POST' }).catch(() => {});
      }
      localStorage.removeItem(CLAVE_SEGURO);
      this.pintar();
      // Avisa a la página para que actualice los paneles que dependen de la sesión.
      window.dispatchEvent(new CustomEvent('sesion-cambiada'));
    },
    // URL de la foto del usuario con sesión, o null.
    foto() {
      const s = this.actual();
      return s ? fotoGuardada(s.usuario) : null;
    },
    // Guarda la foto de un usuario (una url nula la quita), repinta el encabezado y avisa a la página.
    ponerFoto(usuario, url) {
      try {
        if (url) localStorage.setItem(PREFIJO_FOTO + usuario, url);
        else localStorage.removeItem(PREFIJO_FOTO + usuario);
      } catch (e) {}
      this.pintar();
      window.dispatchEvent(new CustomEvent('foto-cambiada', { detail: { usuario, url } }));
    },
    // Consulta al servidor la foto guardada del usuario con sesión, que se conserva entre reinicios y navegadores.
    async cargarFoto() {
      const s = this.actual();
      if (!s) return;
      try {
        const r = await fetch('/api/perfil/foto/' + encodeURIComponent(s.usuario));
        if (!r.ok) return;
        const d = await r.json();
        const url = d.url || null;
        if (url !== fotoGuardada(s.usuario)) this.ponerFoto(s.usuario, url);
      } catch (e) { /* Sin servidor disponible se conserva la copia local. */ }
    },
    // Encabezado como el de un sitio real: foto o inicial, nombre registrado y rol. Sin
    // sesión se muestra el botón "Iniciar sesión". Una sesión secuestrada se ve igual que
    // una legítima, porque para la víctima el robo es invisible.
    pintar() {
      const cont = document.getElementById('sesionGlobal');
      if (!cont) return;
      const s = this.actual();
      if (!s) {
        cont.innerHTML = '<a class="btn-login-mini" href="' + PAGINA_LOGIN + '#login">Iniciar sesión</a>';
        return;
      }
      const nombre = s.nombre || s.usuario || '';
      const inicial = nombre.trim().charAt(0) || '?';
      cont.innerHTML =
        '<div class="perfil-sesion">' +
          '<div class="avatar-sesion"></div>' +
          '<div class="datos-sesion">' +
            '<span class="nombre-sesion"></span>' +
            '<span class="rol-sesion"></span>' +
          '</div>' +
          '<button class="cerrar" type="button">Salir</button>' +
        '</div>';
      cont.querySelector('.avatar-sesion').textContent = inicial;
      cont.querySelector('.nombre-sesion').textContent = nombre;
      cont.querySelector('.rol-sesion').textContent = s.rol || '';
      cont.querySelector('.cerrar').onclick = () => Sesion.cerrar();
      // Si hay foto, reemplaza la inicial cuando termine de cargar; si falla, se conserva la inicial.
      const url = fotoGuardada(s.usuario);
      if (url) {
        const img = new Image();
        img.className = 'avatar-sesion';
        img.alt = '';
        img.onload = () => {
          const av = cont.querySelector('.avatar-sesion');
          const s2 = Sesion.actual();
          if (av && s2 && s2.usuario === s.usuario && fotoGuardada(s.usuario) === url) av.replaceWith(img);
        };
        img.src = url;
      }
    }
  };
  window.Sesion = Sesion;

  // ---- Interruptor global Vulnerable / Seguro ----
  // El estado se guarda en localStorage para que aplique en todas las páginas. Las
  // demostraciones (app.js) leen este estado y reaccionan al evento 'modo-cambiado'.
  const CLAVE_MODO = 'modoDemo';
  function modoActual() { return localStorage.getItem(CLAVE_MODO) || 'vulnerable'; }
  function pintarSwitch() {
    const sg = document.getElementById('sesionGlobal');
    if (!sg || !sg.parentNode) return;
    let cont = document.getElementById('switchGlobal');
    if (!cont) {
      cont = document.createElement('div');
      cont.id = 'switchGlobal';
      cont.className = 'modo-sel';
      cont.style.marginLeft = '12px';
      cont.innerHTML = '<button class="modo" data-modo="vulnerable">Vulnerable</button>'
        + '<button class="modo" data-modo="seguro">Seguro</button>';
      sg.insertAdjacentElement('afterend', cont); // A la derecha del botón de sesión.
      cont.querySelectorAll('.modo').forEach((b) => b.addEventListener('click', () => {
        localStorage.setItem(CLAVE_MODO, b.dataset.modo);
        pintarSwitch();
        window.dispatchEvent(new CustomEvent('modo-cambiado', { detail: b.dataset.modo }));
      }));
    }
    const m = modoActual();
    cont.querySelectorAll('.modo').forEach((b) => b.classList.toggle('activa', b.dataset.modo === m));
  }

  // ---- Pestaña activa del menú según la página y el ancla de la URL ----
  function paginaActual() { return location.pathname.split('/').pop() || 'index.html'; }
  function marcarNav() {
    const aqui = paginaActual() + location.hash;
    const base = paginaActual();
    document.querySelectorAll('.menu .tab-nav').forEach((a) => {
      const href = a.getAttribute('href') || '';
      a.classList.toggle('activa', href === aqui || (!location.hash && href === base));
    });
  }
  addEventListener('hashchange', marcarNav);

  Sesion.pintar();
  Sesion.cargarFoto();
  pintarSwitch();
  marcarNav();
})();