# Security Module

Microservicio de seguridad construido con **Spring Boot** para centralizar la autenticacion, los usuarios, los roles, los permisos y las sesiones. El acceso a los endpoints se valida mediante JWT y un sistema de autorizacion dinamica basado en permisos almacenados en MySQL.

## Caracteristicas

- Autenticacion mediante email y contraseña.
- Generacion y validacion de JWT HS256 con una duracion de 40 minutos.
- Contraseñas cifradas con BCrypt (factor de coste 12).
- Gestion completa de usuarios, roles y permisos.
- Relaciones entre usuarios y roles.
- Relaciones entre roles y permisos.
- Gestion de sesiones asociadas a cada usuario.
- Autorizacion dinamica para HTTP `GET`, `POST`, `PUT` y `DELETE`.
- Validacion de solicitudes con Bean Validation.
- Manejo centralizado de excepciones.
- Persistencia con Spring Data JPA y MySQL.

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Java 17 | Lenguaje de ejecucion |
| Spring Boot 4.2.0 | Framework principal |
| Spring Security / OAuth2 Resource Server | Autenticacion y autorizacion |
| Spring Data JPA / Hibernate | Persistencia |
| MySQL | Base de datos |
| Nimbus JOSE/JWT | Generacion y validacion de JWT |
| BCrypt | Hash de contraseñas |
| Lombok | Reduccion de codigo repetitivo |
| Maven Wrapper | Compilacion y ejecucion |

## Requisitos

- JDK 17 o superior.
- MySQL 8 o compatible.
- Maven no es necesario: el proyecto incluye `mvnw` y `mvnw.cmd`.

## Configuracion

### 1. Crear la base de datos

```sql
CREATE DATABASE security_module_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

### 2. Configurar el acceso

El archivo [application.properties](src/main/resources/application.properties) contiene la configuracion predeterminada:

```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/security_module_db
spring.datasource.username=root
spring.datasource.password=TU_CONTRASENA
spring.jpa.hibernate.ddl-auto=update
security.jwt.secret=${JWT_SECRET:TU_SECRETO_DE_AL_MENOS_32_BYTES}
```

La propiedad `spring.jpa.hibernate.ddl-auto=update` permite que Hibernate cree o actualice las tablas al iniciar la aplicacion.

### 3. Configurar el secreto JWT

Es obligatorio proporcionar un secreto con al menos 32 bytes.

En Windows PowerShell:

```powershell
$env:JWT_SECRET="reemplaza-esta-clave-con-una-clave-secreta-larga-y-segura"
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
export JWT_SECRET="reemplaza-esta-clave-con-una-clave-secreta-larga-y-segura"
./mvnw spring-boot:run
```

> **Importante:** no reutilices ni publiques las credenciales configuradas actualmente en el repositorio. Sustituye el secreto JWT y la contraseña de MySQL por valores propios antes de desplegar el proyecto.

## Ejecucion

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/macOS

```bash
chmod +x ./mvnw
./mvnw spring-boot:run
```

La API quedara disponible en `http://localhost:8080`.

## Pruebas

Ejecuta la prueba del contexto de Spring Boot:

```powershell
.\mvnw.cmd test
```

## Modelo de datos

El modelo utiliza relaciones entre usuarios, roles y permisos:

```text
User ─────< UserRole >───── Role ─────< RolePermission >───── Permission
  │                                                            │
  └────────────────────< Session >──────────────────────────────┘
```

| Entidad | Responsabilidad |
| --- | --- |
| `User` | Datos de identidad y contraseña cifrada |
| `Role` | Nombre y descripcion de un rol |
| `Permission` | Metodo HTTP y URL autorizables |
| `UserRole` | Relacion N:N entre usuarios y roles |
| `RolePermission` | Relacion N:N entre roles y permisos |
| `Session` | Token, fecha de expiracion y codigo 2FA opcional |

## Seguridad y flujo de autorizacion

1. Un usuario inicia sesion con `POST /auth/login`.
2. `AuthService` busca el usuario por email y compara la contraseña con BCrypt.
3. `JwtService` genera un JWT firmado con HMAC SHA-256.
4. El cliente envia el token en cada solicitud protegida:

```http
Authorization: Bearer <access_token>
```

5. `DynamicAuthorizationManager` obtiene el identificador del usuario desde el claim `sub`.
6. Busca en la base de datos si alguno de sus roles posee un permiso para combinar el metodo HTTP y la URL solicitados.
7. Si existe el permiso, permite el acceso; en caso contrario, deniega la solicitud.

El unico endpoint permitido sin autenticacion es `POST /auth/login`.

### Formato del login

```http
POST /auth/login
Content-Type: application/json

{
  "email": "usuario@example.com",
  "password": "Contrasena1!"
}
```

Respuesta:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresAt": "2026-11-28T18:04:49Z"
}
```

El campo `expiresAt` es una fecha Instant y el token expira 40 minutos despues de emitirse.

## API REST

### Autenticacion

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/auth/login` | Inicia sesion y devuelve un JWT |

### Usuarios

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/users` | Crea un usuario |
| `GET` | `/users` | Lista los usuarios |
| `GET` | `/users/{id}` | Obtiene un usuario |
| `PUT` | `/users/{id}` | Actualiza un usuario |
| `DELETE` | `/users/{id}` | Elimina un usuario |
| `GET` | `/users/{id}/detail-with-sessions` | Consulta un usuario y sus sesiones |

Para crear un usuario se requieren `name`, `email` y `password`. La contraseña debe tener entre 8 y 72 caracteres e incluir mayuscula, minuscula, numero y caracter especial.

### Roles

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/roles` | Crea un rol |
| `GET` | `/roles` | Lista los roles |
| `GET` | `/roles/{id}` | Obtiene un rol |
| `PUT` | `/roles/{id}` | Actualiza un rol |
| `DELETE` | `/roles/{id}` | Elimina un rol |

### Permisos

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/permissions` | Crea un permiso |
| `GET` | `/permissions` | Lista los permisos |
| `GET` | `/permissions/{id}` | Obtiene un permiso |
| `PUT` | `/permissions/{id}` | Actualiza un permiso |
| `DELETE` | `/permissions/{id}` | Elimina un permiso |

Un permiso contiene una `url` y un `method`; ambos deben ser unicos en conjunto.

### Asignacion de roles a usuarios

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/user-roles` | Asigna un rol a un usuario |
| `GET` | `/user-roles` | Lista todas las asignaciones |
| `GET` | `/user-roles/users/{userId}` | Lista los roles de un usuario |
| `GET` | `/user-roles/roles/{roleId}` | Lista los usuarios de un rol |
| `DELETE` | `/user-roles/{userId}/{roleId}` | Desasigna un rol |

### Asignacion de permisos a roles

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/role-permissions` | Asigna un permiso a un rol |
| `GET` | `/role-permissions` | Lista todas las asignaciones |
| `GET` | `/role-permissions/roles/{roleId}` | Lista los permisos de un rol |
| `GET` | `/role-permissions/permissions/{permissionId}` | Lista los roles con un permiso |
| `DELETE` | `/role-permissions/{roleId}/{permissionId}` | Desasigna un permiso |

### Sesiones

| Metodo | Endpoint | Descripcion |
| --- | --- | --- |
| `POST` | `/users/{userId}/sessions` | Crea una sesion |
| `GET` | `/users/{userId}/sessions` | Lista las sesiones de un usuario |
| `GET` | `/users/{userId}/sessions/{sessionId}` | Obtiene una sesion |
| `PUT` | `/users/{userId}/sessions/{sessionId}` | Actualiza una sesion |
| `DELETE` | `/users/{userId}/sessions/{sessionId}` | Elimina una sesion |

Una sesion requiere un token, una fecha de expiracion futura y puede incluir un codigo 2FA de 6 a 10 caracteres.

## Manejo de errores

Las respuestas de error se centralizan mediante `GlobalExceptionHandler`. Las validaciones DTO, los conflictos de datos y las excepciones de aplicacion se convierten en respuestas HTTP consistentes.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/com/devhytz/security_module/
│   │   ├── authorization/  # Autorizacion dinamica
│   │   ├── config/         # Spring Security y JWT
│   │   ├── controller/     # Endpoints REST
│   │   ├── dto/            # Solicitudes y respuestas
│   │   ├── entity/         # Entidades JPA
│   │   ├── exception/      # Excepciones y respuestas globales
│   │   ├── mapper/         # Conversion entre entidades y DTO
│   │   ├── repository/     # Acceso a datos
│   │   └── service/        # Logica de negocio
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/devhytz/security_module/
        └── SecurityModuleApplicationTests.java
```

## Consideraciones adicionales

- Configura HTTPS y una gestion segura de secretos antes de produccion.
- Define variables de entorno para todas las credenciales de base de datos.
- Revisa y limita las URLs registradas como permisos.
- Implementa rotacion periodica de la clave JWT y revocacion de sesiones si se requiere.
- Ajusta `spring.jpa.hibernate.ddl-auto` a `validate` o administra migraciones con una herramienta como Flyway/Liquibase en entornos gestionados.
