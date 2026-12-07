// Reglas de color del panel de detalle del visualizador.
// Cada regla tiene la forma [expresión, color, etiqueta, explicación]. Se aplican en orden, y
// un fragmento que ya coloreó una regla no lo modifica la siguiente.
// Se consultan como REGLAS[tipo][modo], o REGLAS[tipo]['*'] cuando aplican a cualquier modo.
const REGLAS = {
  sql: {
    vulnerable: [
      [/'(?=\s*(?:OR\b|--|#|UNION\b))/i, 'rojo', 'Cierra el texto antes de tiempo',
        'Esta comilla cierra el dato antes de lo previsto. Lo que sigue deja de ser dato y se ejecuta como código SQL.'],
      [/--.*$|#.*$/, 'morado', 'Comenta el resto de la consulta',
        'Anula lo que el servidor escribió después, como la revisión de la contraseña.'],
      [/'[^']*'\s*=\s*'[^']*'?|\b\d+\s*=\s*\d+\b/, 'rojo', 'Condición siempre verdadera',
        'Siempre resulta cierta, por eso la base de datos devuelve usuarios aunque la contraseña sea incorrecta.'],
      [/\b(?:OR|UNION)\b/i, 'naranja', 'Cambia la lógica de acceso',
        'Agrega una condición alternativa: basta con que un lado sea verdadero para entrar.'],
      [/'[^']*'/, 'azul', 'Dato pegado al SQL',
        'El texto del usuario se concatenó directo en la consulta, sin parámetros.'],
    ],
    seguro: [
      [/\?/, 'verde', 'Parámetro seguro (?)',
        'La base de datos trata el texto del usuario como dato, nunca como código SQL.'],
    ],
  },
  xss: {
    vulnerable: [
      [/new\s+Image\(\)\.src='[^']+'/, 'rojo', 'Exfiltración silenciosa',
        'Petición oculta hacia el servidor del atacante (puerto 9090) con el token robado en la URL.'],
      [/localStorage\.getItem\([^)]+\)|document\.cookie/, 'morado', 'Robo de la sesión',
        'Lee el token guardado en el navegador. Cualquier script de la página puede leer localStorage.'],
      [/\bon[a-z]+=/i, 'rojo', 'Gancho de JavaScript',
        'Le dice al navegador qué código ejecutar cuando falle la imagen. El comentario se vuelve programa.'],
      [/\bsrc=[^\s>]+/i, 'amarillo', 'Detonador del fallo',
        'Pide una imagen que no existe para provocar el error y disparar onerror.'],
      [/<\/?(?:img|script|svg|iframe)\b|>/i, 'naranja', 'Etiqueta HTML inyectada',
        'El muro usa innerHTML sin escapar, así que esta etiqueta se vuelve real dentro de la página.'],
    ],
    seguro: [
      [/&(?:lt|gt|quot|#39|amp);/, 'verde', 'Carácter escapado',
        'El servidor convirtió el símbolo HTML en texto. El navegador lo dibuja, no lo ejecuta.'],
    ],
  },
  ssrf_fuga: {
    '*': [
      [/"aviso"\s*:\s*"[^"]*"/, 'naranja', 'Servicio interno alcanzado',
        'El servidor cruzó hacia un servicio privado al que el navegador nunca debió llegar.'],
      [/"(?:db_usuario|db_password|aws_secret)"\s*:\s*"[^"]*"/, 'rojo', 'Credenciales internas',
        'El servidor no revisó que la respuesta fuera una imagen y devolvió secretos al atacante.'],
      [/"api_key_pagos"\s*:\s*"[^"]*"/, 'morado', 'Llave privada expuesta',
        'Clave de pagos filtrada por reenviar la respuesta interna.'],
    ],
  },
  ssrf_bloqueo: {
    '*': [[/[\s\S]+/, 'verde', 'Validación previa al envío',
      'Antes de pedir nada, el servidor revisó el esquema, descartó direcciones internas y usó una lista blanca.']],
  },
  http: {
    '*': [
      [/"(?:usuario|contrasena)"\s*:\s*"[^"]*'[^"]*"/, 'rojo', 'Entrada con inyección SQL',
        'Aquí viaja el ataque: el valor trae una comilla simple que va a romper la consulta del servidor.'],
      [/"contenido"\s*:\s*".*<.*"(?=\}\s*$)/, 'rojo', 'Comentario con código',
        'El comentario trae etiquetas HTML y JavaScript escondidos dentro del texto.'],
      [/"url"\s*:\s*"[^"]*(?:localhost|127\.0\.0\.1)[^"]*"/, 'rojo', 'URL interna',
        'Le pide al servidor que visite una dirección interna en lugar de una imagen de internet.'],
      [/"\w+"\s*:\s*"[^"]*"/, 'azul', 'Dato enviado',
        'Valor que escribió el usuario, enviado en el cuerpo de la petición en formato JSON.'],
      [/\b(?:GET|POST|PUT|DELETE)\b/, 'verde', 'Método',
        'GET pide datos al servidor; POST le envía datos, como un formulario o un comentario.'],
      [/\?\S+/, 'naranja', 'Parámetro en la URL',
        'Valor que manda el usuario dentro de la dirección. El servidor no debe confiar en él.'],
      [/\/api\/\S+/, 'gris', 'Ruta del endpoint',
        'Qué parte del servidor atiende la petición; "vulnerable" o "seguro" indica qué versión del código responde.'],
      [/HTTP\/1\.1/, 'gris', 'Versión del protocolo', 'Versión de HTTP con la que habla el navegador.'],
      [/Host:\s*\S+/, 'morado', 'Host', 'Servidor y puerto al que va dirigida la petición.'],
      [/Content-Type:\s*\S+/, 'amarillo', 'Tipo de contenido', 'Avisa al servidor que el cuerpo viene en formato JSON.'],
    ],
  },
  error: {
    vulnerable: [
      [/StatementCallback;\s*bad SQL grammar/i, 'amarillo', 'Delata el framework',
        'Confirma que el backend usa Java y Spring JDBC.'],
      [/\[SELECT [^\]]+\]|SELECT\s+[^\n;\]]+FROM\s+\w+[^\n;\]]*/i, 'rojo', 'Expone la consulta exacta',
        'Revela la tabla, las columnas y que el parámetro se concatena directo en el SQL.'],
      [/com\.mysql[\w.]+Exception|MySQL server version/, 'naranja', 'Delata el motor de BD',
        'Confirma que la base de datos es MySQL, así el atacante busca ataques para ese motor.'],
      [/Unknown column '[^']+'/i, 'morado', 'Mapa de columnas',
        'Indica qué columnas existen, lo que ayuda a reconstruir la estructura interna.'],
    ],
    seguro: [
      [/ERR-\d+/, 'azul', 'Código de referencia',
        'Identificador neutro para buscar el detalle solo en los logs del servidor.'],
      [/Ocurri[oó] un error\.[^.(]+/i, 'verde', 'Mensaje genérico',
        'Avisa que algo falló sin revelar tecnología, consultas ni estructura.'],
    ],
  },
};

// XSS basado en DOM. A diferencia del muro, aquí la carga no se escapa: en modo seguro llega
// a la página igual que en el ataque, con < > y comillas, pero se escribe con textContent.
// Por eso en modo seguro se resaltan las mismas partes que en el ataque, en verde y con una
// explicación de por qué no tienen efecto.
REGLAS.xss_dom = {
  vulnerable: REGLAS.xss.vulnerable,
  seguro: REGLAS.xss.vulnerable.map(([re, , etq]) => [re, 'verde', etq + ' (solo texto)',
    'Esta parte llega igual que en el ataque, pero el navegador la escribe como letras en la página ' +
    'en lugar de interpretarla como código. Por eso no hace nada.']),
};

// Divide el texto en segmentos {t, col, etq, exp} según una lista de reglas.
function aplicarReglas(texto, reglas) {
  let segs = [{ t: String(texto || '') }];
  for (const [re, col, etq, exp] of reglas) {
    const g = new RegExp(re.source, re.flags.replace('g', '') + 'g');
    segs = segs.flatMap((s) => {
      if (s.col) return [s];
      const out = []; let ult = 0;
      for (const m of s.t.matchAll(g)) {
        if (!m[0]) continue;
        if (m.index > ult) out.push({ t: s.t.slice(ult, m.index) });
        out.push({ t: m[0], col, etq, exp });
        ult = m.index + m[0].length;
      }
      if (ult < s.t.length) out.push({ t: s.t.slice(ult) });
      return out;
    });
  }
  return segs;
}

// Casos que no se resuelven solo con expresiones: la URL del SSRF y el token JWT.
function disecar(tipo, texto, modo) {
  const txt = String(texto || '');
  if (tipo === 'ssrf_url') {
    const m = txt.match(/^(\w+:\/\/)([^\/\s?#]+)(.*)$/);
    if (!m) return null;
    const interna = /^(localhost|127\.|10\.|192\.168\.|169\.254\.|0\.0\.0\.0)/i.test(m[2]);
    return [
      { t: m[1], col: 'azul', etq: 'Esquema', exp: 'Protocolo que usará el servidor (en ataques reales también prueban file://).' },
      interna
        ? { t: m[2], col: 'rojo', etq: 'Destino interno', exp: 'Desde internet no se alcanza, pero el servidor sí puede llegar.' }
        : { t: m[2], col: 'verde', etq: 'Servidor externo', exp: 'Dirección externa de donde se descargará la imagen.' },
      { t: m[3], col: interna ? 'naranja' : 'gris', etq: interna ? 'Recurso interno sensible' : 'Ruta',
        exp: interna ? 'No es una imagen: es un endpoint interno con configuración y credenciales.' : 'Ruta del recurso pedido.' },
    ];
  }
  if (tipo === 'jwt') {
    const m = txt.match(/^([\s\S]*?)([\w-]+)\.([\w-]+)\.([\w-]+)([\s\S]*)$/);
    if (!m) return null;
    return [
      { t: m[1] },
      { t: m[2], col: 'azul', etq: 'Cabecera', exp: 'Tipo de token y algoritmo de firma.' }, { t: '.' },
      { t: m[3], col: 'morado', etq: 'Cuerpo', exp: 'Va en Base64, no cifrado: quien lo roba lee usuario, nombre y rol.' }, { t: '.' },
      { t: m[4], col: 'rojo', etq: 'Firma', exp: 'Mientras siga vigente, quien presente el token entra como la víctima.' },
      { t: m[5] },
    ];
  }
  const r = REGLAS[tipo];
  const lista = r && (r[modo] || r['*']);
  return lista ? aplicarReglas(txt, lista) : null;
}