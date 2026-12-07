// Funciones de acceso a la API del sitio.
// API vacía significa rutas relativas. El frontend lo sirve el mismo Spring Boot que la API
// (mismo origen), así que /api/... funciona en cualquier puerto o dominio sin habilitar CORS.
const API = '';

async function apiLogin(modo, usuario, contrasena) {
  const r = await fetch(`${API}/api/seguridad/${modo}/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ usuario, contrasena })
  });
  return r.json();
}

async function apiPublicar(autor, contenido) {
  await fetch(`${API}/api/publicaciones`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ autor, contenido })
  });
}

async function apiMuro(modo) {
  return (await fetch(`${API}/api/publicaciones/${modo}`)).json();
}

// Buscador: el término viaja en la URL, que es donde ocurre el XSS reflejado.
async function apiBuscar(modo, q) {
  return (await fetch(`${API}/api/buscar/${modo}?q=${encodeURIComponent(q)}`)).json();
}

// usuario indica de quién es la foto. El servidor la guarda si la dirección es aceptada.
async function apiFoto(modo, url, usuario) {
  const r = await fetch(`${API}/api/perfil/foto/${modo}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ url, usuario })
  });
  return r.json();
}