# Impulsus — Backend

Planificador de tareas con backend Spring Boot 3.5 (Java 21, arquitectura hexagonal, JPA y MySQL)
y frontend estático que se comunica con la API a través de CORS.

## Requisitos

- Java 21+
- Maven 3.x
- Docker o Podman con MySQL 8.0
- Python 3 (para servir el frontend estático)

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

## 1. Levantar MySQL

### Opción A: Docker

```bash
docker run -d --name impulsus-mysql \
  -e MYSQL_ROOT_PASSWORD=gencol123 \
  -e MYSQL_DATABASE=impulsus \
  -e MYSQL_USER=root \
  -e MYSQL_PASSWORD=gencol123 \
  -p 3306:3306 \
  mysql:8.0
```

### Opción B: Podman

```bash
podman run -d --name impulsus-mysql \
  -e MYSQL_ROOT_PASSWORD=gencol123 \
  -e MYSQL_DATABASE=impulsus \
  -e MYSQL_USER=root \
  -e MYSQL_PASSWORD=gencol123 \
  -p 3306:3306 \
  mysql:8.0
```

Si ya existe el contenedor del bootcamp (`bc-generation-col`), basta con:

```bash
podman start bc-generation-col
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
por defecto se salta si no hay Docker/Podman disponible.

Con Docker:

```bash
mvn -Dtest=MySqlPersistenceTest test
```

Con Podman (ajusta `DOCKER_HOST` al socket de tu máquina Podman):

```bash
DOCKER_HOST=unix://$HOME/.docker/run/docker.sock TESTCONTAINERS_RYUK_DISABLED=true \
  mvn -Dtest=MySqlPersistenceTest test
```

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

Ejemplo:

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

## Instrucciones específicas de Podman

Si usas Podman, consulta `run-back-podman.md`.