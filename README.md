# Hotel Gran Santiago – Backend de administración de usuarios

API REST en **Spring Boot 4.1.3 + Java 17 + MySQL**, documentada con **Swagger**.
Es el backend del panel de administración de usuarios (frontend React: `hotel-admin-usuarios`).

## Requisitos

- Java 17 o superior
- XAMPP con MySQL encendido (puerto 3306, usuario `root` sin contraseña)
- No se necesita instalar Maven: el proyecto trae `mvnw`

## Instalación y ejecución

1. En phpMyAdmin, crear la base de datos vacía `hotel_admin_usuarios` (cotejamiento `utf8mb4_general_ci`).
   Las tablas las crea Hibernate automáticamente.
2. En la carpeta del proyecto (CMD): `mvnw spring-boot:run`
3. Swagger: http://localhost:8080/swagger-ui.html
4. Pruebas unitarias: `mvnw test`

Si la base está vacía, al iniciar se crean 3 usuarios de ejemplo (`DatosIniciales.java`): un administrador, un vendedor y un cliente.

## Arquitectura (capas)

```
controller  -> recibe la petición HTTP y responde (UsuarioController)
service     -> lógica de negocio (UsuarioService)
repository  -> acceso a MySQL con Spring Data JPA (UsuarioRepository)
model       -> entidad JPA Usuario y enum Rol (tabla "usuario")
dto         -> datos de entrada/salida (la respuesta nunca incluye la contraseña)
config      -> SecurityConfig (CORS), OpenApiConfig (Swagger), PasswordConfig (BCrypt), DatosIniciales
exception   -> excepciones propias y GlobalExceptionHandler (errores en JSON)
```

## Endpoints (v1)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | /api/v1/usuarios | Lista usuarios | 200 |
| GET | /api/v1/usuarios/{id} | Ver un usuario | 200, 404 |
| POST | /api/v1/usuarios | Crear usuario | 201, 400, 409 |
| PUT | /api/v1/usuarios/{id} | Editar usuario (contraseña opcional) | 200, 400, 404, 409 |
| DELETE | /api/v1/usuarios/{id} | Eliminar usuario | 204, 404, 409 |

## Reglas de negocio

- RUN con formato `12345678-9` y único; correo válido y único (se guarda en minúsculas).
- Contraseña de 6 o más caracteres, obligatoria al crear y opcional al editar; se guarda encriptada con BCrypt.
- No se puede eliminar ni quitar el rol ADMIN al único administrador (409).
