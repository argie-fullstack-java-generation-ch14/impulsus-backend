# Impulsus — Backend

Planificador de tareas con backend Spring Boot 3.5 (Java 21, arquitectura hexagonal, JPA y MySQL)
y frontend estático que se comunica con la API a través de CORS.

## Requisitos

- Java 21+
- Maven 3.x
- Podman (o Docker) con MySQL
- Python 3 (para servir el frontend)

## Variables de entorno (`.env`)

Copia `.env.example` a `.env` y ajusta las credenciales de MySQL:

```
DB_NAME=impulsus
DB_USER=root
DB_PASSWORD=gencol123
DB_ROOT_PASSWORD=gencol123
DB_PORT=3306
DB_URL=jdbc:mysql://localhost:3306/impulsus?createDatabaseIfNotExist=true
```

## 1. Levantar MySQL (Podman)

Si ya existe el contenedor del bootcamp:

```bash
podman start bc-generation-col
```

O crear uno nuevo:

```bash
podman run -d --name impulsus-mysql \
  -e MYSQL_ROOT_PASSWORD=gencol123 \
  -e MYSQL_DATABASE=impulsus \
  -e MYSQL_USER=root \
  -e MYSQL_PASSWORD=gencol123 \
  -p 3306:3306 \
  mysql:8.0
```

El backend ejecuta `schema.sql` y `data.sql` al arrancar (`spring.sql.init`): crea las tablas y el
usuario semilla `Argie Rincon` (ADMIN).

## 2. Levantar el backend

Desde `impulsus-backend/`:

```bash
mvn spring-boot:run   # API en http://localhost:8080
```

Requiere que exista `.env` en esa carpeta. El puerto se define con `server.port=8080`.

### Pruebas

```bash
mvn test          # pruebas unitarias/de integración con H2 (no necesitan MySQL)
```

Hay una prueba de persistencia contra MySQL real (`MySqlPersistenceTest`) que usa Testcontainers;
por defecto se salta si no hay Docker/Podman disponible. Para ejecutarla contra el socket de
Podman:

```bash
DOCKER_HOST=unix://$HOME/.docker/run/docker.sock TESTCONTAINERS_RYUK_DISABLED=true \
  mvn -Dtest=MySqlPersistenceTest test
```

(Ajusta `DOCKER_HOST` al socket de tu máquina Podman.)

## 3. Levantar el frontend

Desde `impulsus-frontend/src/`:

```bash
python3 -m http.server 5500 --bind 127.0.0.1
```

Abrir `http://127.0.0.1:5500/`.

El backend permite CORS para los orígenes `http://127.0.0.1:5500` y `http://localhost:5500`.

## 4. Endpoints (base `/api`)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/tasks?status=` | Todas las tareas, opcionalmente filtradas por estado |
| GET | `/api/tasks/{id}` | Detalle de una tarea |
| POST | `/api/tasks` | Crear tarea |
| PUT | `/api/tasks/{id}` | Actualizar tarea completa (incluye reasignar/quitar responsable) |
| DELETE | `/api/tasks/{id}` | Eliminar tarea |
| POST | `/api/tasks/{id}/comments` | Agregar comentario |
| PUT | `/api/tasks/{id}/comments/{commentId}` | Editar comentario |
| DELETE | `/api/tasks/{id}/comments/{commentId}` | Eliminar comentario |
| GET | `/api/users` | Usuarios/equipo (sidebar y selector de responsable) |
| GET | `/api/categories` | 8 categorías fijas |
| GET | `/api/statuses` | 6 estados de tarea |
| GET | `/api/metrics` | Conteo de tareas por estado |

Ejemplos de request/response:

**Crear tarea**

```bash
curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' \
  -d '{"title":"Revisar planificación","description":"Revisar tareas del sprint","userId":1,
       "dueDate":"15/12/2026","status":"in-progress","category":"proposito-carrera",
       "tags":["urgente","backend"]}'
```

Respuesta (201):

```json
{
  "id": 1,
  "title": "Revisar planificación",
  "description": "Revisar tareas del sprint",
  "assignee": {"id": 1, "name": "Argie Rincon", "src": "https://.../avatar.svg"},
  "dueDate": "15/12/2026",
  "status": "in-progress",
  "category": "proposito-carrera",
  "tags": ["urgente", "backend"],
  "comments": [],
  "createdAt": "2026-12-01T10:00:00",
  "updatedAt": "2026-12-01T10:00:00"
}
```

**Listar tareas**

```bash
curl "localhost:8080/api/tasks?status=done"
```

**Obtener tarea por id**

```bash
curl "localhost:8080/api/tasks/1"
```

**Actualizar tarea**

```bash
curl -X PUT localhost:8080/api/tasks/1 -H 'Content-Type: application/json' \
  -d '{"title":"Revisar planificación","description":"Revisar tareas del sprint","userId":1,
       "dueDate":"20/12/2026","status":"done","category":"vitalidad-cuerpo","tags":["backend"]}'
```

**Agregar comentario**

```bash
curl -X POST localhost:8080/api/tasks/1/comments -H 'Content-Type: application/json' \
  -d '{"text":"Avanzó la revisión"}'
```

**Métricas**

```bash
curl "localhost:8080/api/metrics"
```

Respuesta:

```json
{ "byStatus": { "pending": 0, "in-progress": 0, "in-review": 0, "blocked": 0, "paused": 0, "done": 1 } }
```

## Flujo de datos

```
Frontend (fetch, origen http://127.0.0.1:5500)
   ↓ HTTP GET/POST/PUT/DELETE (CORS)
Backend Controller (@RestController, /api/*)
   ↓ Service (@Service, @Transactional)
   ↓ Repository Port
   ↓ Persistence Adapter (JPA + Spring Data)
   ↓ SQL
MySQL (InnoDB)
   ↑ resultado vuelve por el mismo camino
Respuesta JSON (camelCase) → Frontend
```

## Arquitectura

```
com.impulsus
├── domain            modelo (Task, Comment, User, TaskStatus, Category) y excepciones
├── application       puertos de entrada (casos de uso) y de salida (repositorios), servicios
├── infrastructure    web (controladores, DTOs, manejo de errores) y persistencia (entidades JPA,
│                     repositorios Spring Data y adaptadores)
└── ImpulsusApplication
```

El dominio no depende de Spring ni de JPA. Los adaptadores de persistencia traducen entre
entidades JPA y el modelo de dominio.

## Pendiente a propósito

Autenticación, JWT, roles y OAuth2 (se agregan en fases posteriores).

## Resumen de cambios respecto a la base original (`impulsus-backend`)

La base original era un snapshot `00-base` con paquete `com.taskhub`, aplicación `TaskHubApplication`, modelo `taskhub` y solo CRUD básico de tareas (`ownerId`, estados `PENDING/IN_PROGRESS/COMPLETED` vía PATCH) sin comentarios ni métricas.

Cambios realizados:

- **Paquete y aplicación**: `com.taskhub` → `com.impulsus`; `TaskHubApplication` → `ImpulsusApplication`; `spring.application.name=impulsus`.
- **Dominio**: modelo `Task`, `Comment`, `User`, `TaskStatus` (6 estados: `pending`, `in-progress`, `in-review`, `blocked`, `paused`, `done`) y `Category` con puertos de entrada/salida (arquitectura hexagonal).
- **Persistencia**: entidades JPA `TaskEntity`, `UserEntity`, `CommentEntity`; repositorios Spring Data; adaptadores `TaskPersistenceAdapter`, `UserPersistenceAdapter`, `CommentPersistenceAdapter`; esquema SQL con `user_id` (FK a `users`), `due_date`, `category`, `tags` (JSON) y tabla `task_comments`; `src` en `users`.
- **Aplicación**: `TaskService`, `CommentService`, `UserService` con `@Service`/`@Transactional` y casos de uso (`TaskUseCase`, `CommentUseCase`, `UserUseCase`).
- **Web**: controladores `/api/tasks`, `/api/tasks/{id}/comments`, `/api/users`, `/api/categories`, `/api/statuses`, `/api/metrics`; DTOs con nombres camelCase; `GlobalExceptionHandler`; `DueDateFormatter` (`dd/MM/yyyy`); `StatusCatalog` y `CategoryCatalog`; `WebConfig` (CORS para `http://127.0.0.1:5500` y `http://localhost:5500`).
- **Validaciones**: `title` (9-150), `description` (16-1000), `userId` requerido, `CommentRequest.text` (no vacío, máx. 2000).
- **Tests**: `TaskApiTest`, `CommentApiTest`, `UserApiTest`, `CategoryApiTest`, `StatusApiTest`, `MetricsApiTest`, `MySqlPersistenceTest` (Testcontainers, salta sin Docker/Podman) y clase de soporte `ApiTestSupport`.
- **Commits**: históricos en bloques lógicos por capa (dominio, aplicación, persistencia, web, tests).