# authentication-service

Servicio de autenticación de DonaTrack: registro de credenciales, login y emisión/validación de tokens JWT
para que el cliente liviano consuma los servicios de dominio.

> Estado: implementado `POST /auth/registro`.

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
├── security/          # JWT: generación, validación y filtro
└── exceptions/        # excepciones de negocio y handler global
```

## Levantarlo

```bash
docker compose up -d mysql                              # desde la raíz del repo
mvn -pl authentication-service -am spring-boot:run      # puerto 8096
```

Variables: `SERVER_PORT`, `AUTHENTICATION_DB_URL`, `AUTHENTICATION_DB_USER`, `AUTHENTICATION_DB_PASSWORD`,
`JWT_SECRET`, `JWT_EXPIRATION_MS`.
