# ssr — cliente liviano de DonaTrack

Interfaz web renderizada en el servidor (SSR) con Thymeleaf, siguiendo MVC (Entrega 5).
No tiene base de datos ni lógica de negocio: obtiene todos los datos de las APIs REST de los servicios
y orquesta los casos de uso que involucran a más de uno (por ejemplo, el registro).

> Estado: estructura base, sin funcionalidades implementadas.

## Estructura (MVC)

```
src/main/java/ar/edu/utn/frba/ddsi/ssr/
├── SsrApplication.java
├── controllers/   # C: reciben la request, piden datos y eligen la vista
├── clients/       # M: un cliente HTTP por servicio (auth, donaciones, logística, incentivos)
├── dto/           # M: datos que reciben/devuelven las APIs y formularios
├── config/        # configuración transversal (interceptor de rol, token en cada request)
└── session/       # datos de la sesión del usuario (token, id, rol)

src/main/resources/
├── templates/     # V: layout común + una carpeta por área (publico, acceso, donante, entidad, admin)
└── static/        # V: css (design tokens), js (mapas), img
```

## Levantarlo

```bash
mvn -pl ssr -am spring-boot:run      # puerto 8090
```

Variables: `SERVER_PORT`, `AUTH_URL`, `DONACIONES_URL`, `LOGISTICA_URL`, `INCENTIVOS_URL`.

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
