# ssr — cliente liviano de DonaTrack

Interfaz web renderizada en el servidor (SSR) con Thymeleaf, siguiendo MVC (Entrega 5).
No tiene base de datos ni lógica de negocio: obtiene todos los datos de las APIs REST de los servicios
y orquesta los casos de uso que involucran a más de uno (por ejemplo, el registro).

> Estado: inicio y cierre de sesión, y registro de donantes y entidades beneficiarias.

## Estructura (MVC)

```
src/main/java/ar/edu/utn/frba/ddsi/ssr/
├── SsrApplication.java
├── controllers/   # C: reciben la request, piden datos y eligen la vista
├── clients/       # M: un cliente HTTP por servicio (auth, donaciones, logística, incentivos)
├── services/      # M: casos de uso que coordinan más de un servicio (registro)
├── dto/           # M: datos que reciben/devuelven las APIs y formularios
├── config/        # configuración transversal (interceptor de rol, token en cada request)
└── session/       # datos de la sesión del usuario (token, id, rol)

src/main/resources/
├── templates/     # V: layout común + una carpeta por área (publico, acceso, donante, entidad, admin)
└── static/        # V: css (design tokens), js (mapas), img
```

## Registro

`/registro` ofrece tres tipos de cuenta: persona, organización donante y entidad beneficiaria.
`RegistroService` orquesta el flujo del alta:

1. `POST {auth}/auth/registro` crea la cuenta y devuelve su id.
   Si el email ya existe (409) y la contraseña y el rol coinciden, se **retoma** esa cuenta: es alguien
   que no terminó un registro anterior. Si no coinciden, se informa que el email ya está registrado.
2. `POST {donaciones}/donantes` o `/entidades-beneficiarias` crea el perfil con ese `usuarioId`.
   Es idempotente: si la cuenta ya tiene perfil responde 200 con ese perfil. Un donante importado por CSV
   (sin cuenta) con el mismo documento **y** email queda vinculado a la cuenta (200).
   Donaciones registra los contactos en notificaciones-service.
3. Si donaciones **rechaza** el perfil (4xx), `DELETE {auth}/auth/usuarios/{id}` borra la cuenta
   (compensación, con el header `X-Clave-Interna`).
   Si el resultado es **incierto** (timeout, 5xx, sin red) no se compensa: el perfil pudo haberse guardado.
   Se pide reintentar con el mismo email y contraseña, y el paso 1 retoma la cuenta.
4. Se inicia la sesión y se vuelve a la portada.

Para probarlo tienen que estar levantados MySQL, authentication-service y donaciones-service.

## Levantarlo

```bash
mvn -pl ssr -am spring-boot:run      # puerto 8090
```

Variables: `SERVER_PORT`, `AUTH_URL`, `DONACIONES_URL`, `LOGISTICA_URL`, `INCENTIVOS_URL`,
`AUTH_CLAVE_INTERNA` (igual que en authentication-service), `SERVICIOS_TIMEOUT_CONEXION_MS` (3000)
y `SERVICIOS_TIMEOUT_LECTURA_MS` (10000).

## Estilos (Tailwind CSS 4)

- Fuente: `src/main/frontend/app.css` (paleta "Selva y maíz" en `@theme`, tipografía y radio de esquinas).
- Compilado: `src/main/resources/static/css/app.css` (se versiona, así el SSR corre sin Node).
- Radio de las esquinas de todos los elementos: variable `--radio-esquinas` en `app.css` (clase `rounded-ui`).
- Íconos: Material Symbols como SVG en `templates/layout/iconos.html`. Tipografía: Schibsted Grotesk en `static/fonts`.
  Nada se carga desde servidores externos.

Después de modificar plantillas o `app.css`, recompilar (requiere Node 18+):

```bash
cd ssr
npm install          # la primera vez
npm run css          # compila una vez
npm run css:watch    # recompila solo al guardar
```
