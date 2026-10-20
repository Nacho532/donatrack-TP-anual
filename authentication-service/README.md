# authentication-service

Servicio de autenticación de DonaTrack: registro de credenciales, login y emisión/validación de tokens JWT
para que el cliente liviano consuma los servicios de dominio.

> Estado: implementados `POST /auth/registro`, `POST /auth/login`, `GET /.well-known/jwks.json` (tokens RS256)
> y `DELETE /auth/usuarios/{id}` (interno, compensación del registro).

## Estructura

```
src/main/java/ar/edu/utn/frba/ddsi/authentication/
├── AuthenticationServiceApplication.java
├── config/            # configuración de Spring (SecurityFilterChain, PasswordEncoder, datos iniciales)
├── controllers/       # endpoints REST (/auth/...)
├── dto/request/       # cuerpos de entrada
├── dto/response/      # cuerpos de salida
├── models/entities/   # entidades JPA (Usuario, ...)
├── models/enums/      # Rol, ...
├── models/factories/  # creación de Usuario (Simple Factory)
├── repositories/      # Spring Data JPA
├── services/          # interfaces de casos de uso
├── services/impl/     # implementaciones
├── security/          # emisión de tokens JWT (RS256)
└── exceptions/        # excepciones de negocio y handler global
```

## Levantarlo

```bash
docker compose up -d mysql                              # desde la raíz del repo
mvn -pl authentication-service -am spring-boot:run      # puerto 8096
```

Variables: `SERVER_PORT`, `AUTHENTICATION_DB_URL`, `AUTHENTICATION_DB_USER`, `AUTHENTICATION_DB_PASSWORD`,
`JWT_EXPIRATION_MS`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `AUTH_CLAVE_INTERNA`.

## Endpoints internos

`DELETE /auth/usuarios/{id}` solo lo llama el SSR para deshacer un registro cuando donaciones rechaza el perfil.

- Exige el header `X-Clave-Interna` con el valor de `AUTH_CLAVE_INTERNA` (el mismo en auth y en el SSR).
  Sin header o con otra clave: `403 ACCESO_DENEGADO`. Si la variable queda vacía se rechaza todo.
- Solo borra cuentas `DONANTE` o `ENTIDAD`; `ADMIN` y `CHOFER`: `403 BAJA_NO_PERMITIDA`.
- Es idempotente: si el usuario no existe responde `204`.

## Errores

| Código | HTTP | Cuándo |
|---|---|---|
| `EMAIL_YA_REGISTRADO` | 409 | El email ya tiene cuenta (también si dos registros simultáneos chocan en el índice único). |
| `ROL_NO_PERMITIDO` | 400 | Se intenta registrar `ADMIN` o `CHOFER`. |
| `DATOS_INVALIDOS` / `CUERPO_INVALIDO` | 400 | Falla una validación o el JSON no se puede leer. |
| `CREDENCIALES_INVALIDAS` | 401 | Login con email o contraseña incorrectos. |
| `ACCESO_DENEGADO` / `BAJA_NO_PERMITIDA` | 403 | Endpoint interno sin clave, o baja de una cuenta interna. |
| `CONFLICTO_DE_DATOS` | 409 | Otra violación de una restricción de la base. |
