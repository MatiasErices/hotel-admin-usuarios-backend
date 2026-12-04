# Hotel Gran Santiago – Backend de administración de usuarios

API REST en **Spring Boot 4.1.3 + Java 17 + MySQL**, con autenticación **JWT** por roles y documentación **Swagger**.
Es el backend del panel de administración de usuarios (frontend React: `hotel-admin-usuarios`).

## Requisitos

- Java 17 o superior
- XAMPP con MySQL encendido (puerto 3306, usuario `root` sin contraseña)
- No se necesita instalar Maven: el proyecto trae `mvnw`

## Instalación y ejecución

1. En phpMyAdmin, crear la base de datos vacía `hotel_admin_usuarios` (cotejamiento `utf8mb4_general_ci`).
   Las tablas las crea Hibernate automáticamente.
2. En la carpeta del proyecto (CMD):

   ```
   mvnw spring-boot:run
   ```

3. Swagger: http://localhost:8080/swagger-ui.html
4. Pruebas unitarias:

   ```
   mvnw test
   ```

Si la base está vacía, al iniciar se crean estos usuarios de prueba (`DatosIniciales.java`):

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@hotelgransantiago.cl | Admin2026 |
| VENDEDOR | vendedor@hotelgransantiago.cl | Vende2026 |
| CLIENTE | cliente@correo.cl | Cliente2026 |

## Arquitectura (capas)

```
controller  -> recibe la petición HTTP y responde (UsuarioController, AuthController)
service     -> lógica de negocio (UsuarioService, AuthService)
repository  -> acceso a MySQL con Spring Data JPA (UsuarioRepository)
model       -> entidad JPA Usuario y enum Rol (tabla "usuario")
dto         -> datos de entrada/salida (la respuesta nunca incluye la contraseña)
security    -> JwtService (genera/valida tokens) y JwtAuthFilter (lee el token en cada petición)
config      -> SecurityConfig (reglas por rol, CORS), OpenApiConfig (Swagger), PasswordConfig (BCrypt), DatosIniciales
exception   -> excepciones propias y GlobalExceptionHandler (errores en JSON)
```

## Endpoints (v1)

| Método | Ruta | Descripción | Acceso | Respuestas |
|---|---|---|---|---|
| POST | /api/v1/auth/login | Inicia sesión y devuelve un token JWT | Público | 200, 400, 401 |
| POST | /api/v1/auth/refresh | Entrega un token nuevo (renovación) | Token válido | 200, 401 |
| GET | /api/v1/auth/me | Datos del usuario dueño del token | Token válido | 200, 401 |
| GET | /api/v1/usuarios | Lista usuarios | ADMIN | 200, 401, 403 |
| GET | /api/v1/usuarios/{id} | Ver un usuario | ADMIN | 200, 401, 403, 404 |
| POST | /api/v1/usuarios | Crear usuario | ADMIN | 201, 400, 401, 403, 409 |
| PUT | /api/v1/usuarios/{id} | Editar usuario (contraseña opcional) | ADMIN | 200, 400, 401, 403, 404, 409 |
| DELETE | /api/v1/usuarios/{id} | Eliminar usuario | ADMIN | 204, 401, 403, 404, 409 |

## Reglas de negocio

- RUN con formato `12345678-9` y único; correo válido y único (se guarda en minúsculas).
- Contraseña de 6 o más caracteres, obligatoria al crear y opcional al editar; se guarda encriptada con BCrypt.
- No se puede eliminar ni quitar el rol ADMIN al único administrador (409).

## Seguridad

1. `POST /api/v1/auth/login` valida la contraseña con BCrypt y devuelve un JWT firmado (HMAC-SHA, 1 hora) con el correo y el rol.
2. El frontend envía `Authorization: Bearer <token>` en cada petición.
3. `JwtAuthFilter` verifica firma y expiración, y busca al usuario en la BD para obtener su rol actual.
4. `SecurityConfig`: `/api/v1/usuarios/**` solo ADMIN. Sin token -> 401; otro rol -> 403.
5. Sesión *stateless* (sin cookies), CORS habilitado para `http://localhost:3000`.
