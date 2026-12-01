// API DragonBallApp - sin dependencias (solo Node.js). Ejecutar: node server.js
const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const PORT = process.env.PORT || 3000;
const DB_FILE = path.join(__dirname, 'data.json');

const OPCIONES = [
  'Semilla del ermitaño (Senzu)',
  'Entrenamiento con Kaio-sama',
  'Cámara del tiempo',
  'Esferas del dragón',
  'Nube voladora',
  'Cápsula Hoi-Poi'
];

// Una figura por cada personaje de la API de Dragon Ball (si la API falla, usa esta lista de respaldo)
const FIGURAS_RESPALDO = [
  { id: 1, nombre: 'Goku', precio: 120000 },
  { id: 2, nombre: 'Vegeta', precio: 115000 },
  { id: 3, nombre: 'Piccolo', precio: 95000 },
  { id: 4, nombre: 'Bulma', precio: 90000 },
  { id: 5, nombre: 'Freezer', precio: 140000 },
  { id: 6, nombre: 'Gohan', precio: 130000 }
];
let FIGURAS = FIGURAS_RESPALDO;
let figurasCargadas = false;

async function obtenerFiguras() {
  if (figurasCargadas) return FIGURAS;
  try {
    const r = await fetch('https://dragonball-api.com/api/characters?limit=100');
    const j = await r.json();
    const items = Array.isArray(j.items) ? j.items : [];
    if (items.length) {
      FIGURAS = items.map((p) => ({
        id: p.id,
        nombre: 'Figura de ' + p.name,
        precio: 80000 + (p.id % 7) * 10000   // entre 80.000 y 140.000, siempre el mismo por personaje
      }));
      figurasCargadas = true;
    }
  } catch (e) {
    console.log('No se pudo leer la API de personajes, uso la lista de respaldo');
  }
  return FIGURAS;
}


function leerDB() {
  try { return JSON.parse(fs.readFileSync(DB_FILE, 'utf8')); }
  catch (e) { return { usuarios: [], solicitudes: [], compras: [] }; }
}
function guardarDB(db) { fs.writeFileSync(DB_FILE, JSON.stringify(db, null, 2)); }
function hash(p) { return crypto.createHash('sha256').update(p).digest('hex'); }

// Usuario de prueba: el hosting gratis borra data.json cuando se reinicia,
// así siempre hay un usuario con el que entrar.
function crearUsuarioDemo() {
  if (fs.existsSync(DB_FILE)) return;
  guardarDB({
    usuarios: [{
      id: 1, nombre: 'Usuario Demo', correo: 'demo@dragonball.com',
      password: hash('123456'), fecha_nacimiento: '2000-01-01'
    }],
    solicitudes: [],
    compras: []
  });
}
crearUsuarioDemo();

function responder(res, codigo, obj) {
  const body = JSON.stringify(obj);
  res.writeHead(codigo, { 'Content-Type': 'application/json; charset=utf-8' });
  res.end(body);
}

function leerBody(req) {
  return new Promise((resolve) => {
    let data = '';
    req.on('data', (c) => { data += c; if (data.length > 1e6) req.destroy(); });
    req.on('end', () => { try { resolve(JSON.parse(data || '{}')); } catch (e) { resolve(null); } });
  });
}

function fechaValida(f) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(f)) return false;
  const d = new Date(f + 'T00:00:00Z');
  return !isNaN(d) && d.toISOString().slice(0, 10) === f && d <= new Date();
}

function usuarioPublico(u) {
  return { id: u.id, nombre: u.nombre, correo: u.correo, fecha_nacimiento: u.fecha_nacimiento };
}

const server = http.createServer(async (req, res) => {
  const ruta = req.url.split('?')[0];

  if (req.method === 'GET' && ruta === '/') {
    res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
    return res.end('API DragonBallApp funcionando');
  }

  if (req.method === 'GET' && ruta === '/opciones') {
    return responder(res, 200, { opciones: OPCIONES });
  }

  if (req.method === 'GET' && ruta === '/figuras') {
    return responder(res, 200, { figuras: await obtenerFiguras() });
  }

  if (req.method === 'POST' && ['/registro', '/login', '/solicitudes', '/compras'].includes(ruta)) {
    const b = await leerBody(req);
    if (b === null) return responder(res, 400, { error: 'JSON inválido' });
    const db = leerDB();

    if (ruta === '/registro') {
      const nombre = String(b.nombre || '').trim();
      const correo = String(b.correo || '').trim().toLowerCase();
      const password = String(b.password || '');
      const fecha = String(b.fecha_nacimiento || '').trim();
      if (!nombre || !correo || !password || !fecha)
        return responder(res, 400, { error: 'Todos los campos son obligatorios' });
      if (!/^[\p{L}][\p{L} .'-]*$/u.test(nombre))
        return responder(res, 400, { error: 'El nombre solo puede contener letras' });
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo))
        return responder(res, 400, { error: 'El correo no es válido' });
      if (password.length < 6)
        return responder(res, 400, { error: 'La contraseña debe tener al menos 6 caracteres' });
      if (!fechaValida(fecha))
        return responder(res, 400, { error: 'La fecha no es válida (use yyyy-MM-dd)' });
      if (db.usuarios.some((u) => u.correo === correo))
        return responder(res, 409, { error: 'Ese correo ya está registrado' });
      const u = {
        id: db.usuarios.length ? Math.max(...db.usuarios.map((x) => x.id)) + 1 : 1,
        nombre, correo, password: hash(password), fecha_nacimiento: fecha
      };
      db.usuarios.push(u);
      guardarDB(db);
      return responder(res, 201, { mensaje: 'Registro exitoso', usuario: usuarioPublico(u) });
    }

    if (ruta === '/login') {
      const correo = String(b.correo || '').trim().toLowerCase();
      const password = String(b.password || '');
      if (!correo || !password)
        return responder(res, 400, { error: 'Correo y contraseña son obligatorios' });
      const u = db.usuarios.find((x) => x.correo === correo && x.password === hash(password));
      if (!u) return responder(res, 401, { error: 'Usuario o contraseña incorrectos' });
      return responder(res, 200, { mensaje: 'Bienvenido', usuario: usuarioPublico(u) });
    }

    if (ruta === '/compras') {
      const usuario_id = Number(b.usuario_id);
      const figura_id = Number(b.figura_id);
      const cantidad = Number(b.cantidad);
      if (!usuario_id || !figura_id || !cantidad)
        return responder(res, 400, { error: 'usuario_id, figura_id y cantidad son obligatorios' });
      if (!Number.isInteger(cantidad) || cantidad < 1 || cantidad > 10)
        return responder(res, 400, { error: 'La cantidad debe ser un número entre 1 y 10' });
      if (!db.usuarios.some((u) => u.id === usuario_id))
        return responder(res, 404, { error: 'Usuario no encontrado' });
      const fig = (await obtenerFiguras()).find((f) => f.id === figura_id);
      if (!fig) return responder(res, 400, { error: 'Figura no válida' });
      if (!db.compras) db.compras = [];
      const c = {
        id: db.compras.length + 1, usuario_id, figura_id, figura: fig.nombre,
        cantidad, total: fig.precio * cantidad, fecha: new Date().toISOString()
      };
      db.compras.push(c);
      guardarDB(db);
      return responder(res, 201, { mensaje: 'Compra realizada', compra: c });
    }

    if (ruta === '/solicitudes') {
      const usuario_id = Number(b.usuario_id);
      const opcion = String(b.opcion || '').trim();
      if (!usuario_id || !opcion)
        return responder(res, 400, { error: 'usuario_id y opcion son obligatorios' });
      if (!db.usuarios.some((u) => u.id === usuario_id))
        return responder(res, 404, { error: 'Usuario no encontrado' });
      if (!OPCIONES.includes(opcion))
        return responder(res, 400, { error: 'Opción no válida' });
      const s = {
        id: db.solicitudes.length + 1, usuario_id, opcion, fecha: new Date().toISOString()
      };
      db.solicitudes.push(s);
      guardarDB(db);
      return responder(res, 201, { mensaje: 'Solicitud guardada', solicitud: s });
    }
  }

  responder(res, 404, { error: 'Ruta no encontrada' });
});

server.listen(PORT, () => console.log('Servidor listo en http://localhost:' + PORT));
