# DragonBallApp

App para Android hecha en Java. Tiene login, registro, una lista de personajes de Dragon Ball y una sección para hacer solicitudes y comprar figuras. Usa un servidor propio hecho en Node.js.

## Qué hace la app

- **Login y registro:** valida los campos y guarda los usuarios en el servidor. La sesión queda guardada en SharedPreferences.
- **Home:** lista de personajes con RecyclerView, tomados de la API https://dragonball-api.com. Tiene un buscador por nombre, raza o afiliación.
- **Detalle:** al tocar un personaje se abre otra pantalla con su información completa.
- **Solicitar:** un Spinner con opciones del servidor y un botón que guarda la solicitud.
- **Comprar figuras:** se elige una figura de un personaje, la cantidad y se ve el total. La compra se guarda en el servidor.
- **Configuración:** muestra los datos del usuario y tiene el botón para cerrar sesión.

## Tecnologías

- Java y Android Studio
- Volley para conectarse a las APIs
- Glide para mostrar las imágenes
- Node.js para el servidor (carpeta `servidor`)

## Cómo ejecutarlo

1. **Servidor.** Instala Node.js (versión 18 o superior). Abre una terminal en la carpeta `servidor` y ejecuta:

   ```
   node server.js
   ```

   Debe aparecer `Servidor listo en http://localhost:3000`. Déjala abierta mientras pruebas la app.

2. **App.** Abre el proyecto en Android Studio, espera a que termine Gradle y ejecútala en el emulador. El emulador alcanza el servidor por `http://10.0.2.2:3000` (se configura en `Api.java`).

   Si la pruebas en un celular real, cambia `BASE_URL` en `Api.java` por la IP de tu computador, con los dos en la misma red wifi.

3. **Primer uso.** Regístrate y luego inicia sesión. También existe un usuario de prueba: `demo@dragonball.com` con la contraseña `123456`.

## Rutas del servidor

| Ruta | Para qué sirve |
|---|---|
| `POST /registro` | Registra un usuario |
| `POST /login` | Valida correo y contraseña |
| `GET /opciones` | Opciones del Spinner de Solicitar |
| `POST /solicitudes` | Guarda una solicitud |
| `GET /figuras` | Lista de figuras para comprar |
| `POST /compras` | Guarda una compra |

Los datos se guardan en `servidor/data.json`. Las contraseñas se guardan con hash SHA-256.
