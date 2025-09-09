# TaskPilot-AI — Backend (Spring Boot)

This repository contains the backend service for TaskPilot-AI — a todo application backend built with Java and Spring Boot.

This README documents the project's goals, architecture, API, how to run it locally, configuration, and development notes. The agent and RAG/vector-db components are implemented in a separate Python repository and are not included here.

## Table of contents

- Project overview
- Key features
- Architecture & design
- Tech stack
- Getting started
- Configuration
- API (auth & tasks)
- Data model (summary)
- Security
- Tests
- Deployment
- Contributing
- Related projects
- License

## Project overview

TaskPilot-AI backend provides REST APIs for a todo/task management application. It is responsible for user authentication (JWT), task CRUD operations, task statuses, and basic validation and error handling.

Intention: keep the backend small, secure, and well-documented so it can serve both a web/mobile UI and integrate with an external agent (the separate Python repo) that provides advanced automation and RAG features.

## Key features

- User registration and authentication (JWT)
- Task create, read, update, delete
- Task status management (enum)
- Global exception handling and OpenAPI config
- Simple, testable service layer and repositories

## Architecture & design

- Spring Boot application with layered architecture:
  - controller — REST endpoints
  - service — business logic
  - repository — Spring Data JPA repositories
  - entity/dto — data shapes
- JWT-based stateless authentication with a filter (`JwtFilter`) and utility (`JwtUtil`).
- Global exception handler for consistent API errors.
- OpenAPI configuration for auto-generated API docs (Swagger/OpenAPI).

## Tech stack

- Java 17+ (compatible with the project pom)
- Spring Boot
- Spring Data JPA
- Spring Security (JWT)
- PostgreSQL (preferred) / any relational DB (JPA) — configurable via `application.yml` or `application.properties`
- Maven wrapper (`mvnw` / `mvnw.cmd`)

## Getting started

Prerequisites:

- JDK 17 or newer installed and JAVA_HOME set
- Git
- Maven (optional — the repository includes the Maven wrapper)

Clone and run locally (Windows PowerShell example).

This project uses PostgreSQL as the primary development and production database. You can run Postgres locally using Docker before starting the app.

Start Postgres with Docker (example):

```powershell
# create a network and run postgres
docker network create taskpilot-net; \
docker run --name taskpilot-postgres --network taskpilot-net -e POSTGRES_USER=taskpilot -e POSTGRES_PASSWORD=secret -e POSTGRES_DB=taskpilot -p 5432:5432 -d postgres:15
```

Then run the backend:

```powershell
cd E:\Projects\TaskPilot-AI\backend
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Or run tests only:

```powershell
.\mvnw.cmd test
```

After the application starts, the API will be available at http://localhost:8080 by default (unless overridden in configuration).

## Configuration

Primary configuration files are `src/main/resources/application.yml` and `application.properties` (the project may use either). Important settings:

- server.port — default 8080
- spring.datasource.* — DB connection for JPA (PostgreSQL example below)
- jwt.secret / jwt.expiration — JWT settings (see `JwtUtil`)

Example `application.yml` snippet for PostgreSQL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:taskpilot}
    username: ${DB_USER:taskpilot}
    password: ${DB_PASSWORD:secret}
  jpa:
    hibernate:
      ddl-auto: update # replace with 'validate' or use migrations in production
    show-sql: true

jwt:
  secret: ${JWT_SECRET:replace-me}
  expiration: 3600000
```

Recommended environment variables (example):

- DB_HOST — database host (default: localhost)
- DB_PORT — database port (default: 5432)
- DB_NAME — database name (default: taskpilot)
- DB_USER — database user (default: taskpilot)
- DB_PASSWORD — database password (default: secret)
- JWT_SECRET — secret key used to sign JWTs (keep this secret in production)

When running in production, externalize these variables via your platform (Kubernetes secrets, environment variables, or a secrets manager) and never commit secrets to VCS.

## API

The backend exposes two primary areas: authentication and tasks. The project includes OpenAPI configuration for API documentation.

Base URL: http://localhost:8080

Auth endpoints (examples):

- POST /api/auth/register — register a new user
  - body: { "name": "...", "email": "...", "password": "..." }
- POST /api/auth/login — authenticate and receive JWT
  - body: { "email": "...", "password": "..." }

Example curl (PowerShell-friendly):

```powershell
# register
curl -Method POST -Uri http://localhost:8080/api/auth/register -Body (@{name='Alice'; email='alice@example.com'; password='secret'} | ConvertTo-Json) -ContentType 'application/json'

# login
$res = curl -Method POST -Uri http://localhost:8080/api/auth/login -Body (@{email='alice@example.com'; password='secret'} | ConvertTo-Json) -ContentType 'application/json'
# extract token from response in PowerShell example: $token = ($res | ConvertFrom-Json).accessToken
```

Task endpoints (requires Authorization: Bearer <token>):

- GET /api/tasks — list tasks for the authenticated user
- POST /api/tasks — create task (body: TaskRequest)
- GET /api/tasks/{id} — get task by id
- PUT /api/tasks/{id} — update task
- DELETE /api/tasks/{id} — delete task

Sample request to create a task (PowerShell):

```powershell
$body = @{ title='Buy groceries'; description='Eggs, milk, bread'; dueDate='2025-09-15' } | ConvertTo-Json
curl -Method POST -Uri http://localhost:8080/api/tasks -Headers @{ Authorization = "Bearer $token" } -Body $body -ContentType 'application/json'
```

Check the OpenAPI documentation endpoint (if enabled) for exact request/response DTOs and field validations.

## Data model (summary)

- User — id, name, email, password (hashed), role
- Role — user roles/authorities
- Task — id, title, description, createdAt, dueDate, status (enum), owner/user relationship

DTOs (TaskRequest, TaskResponse, AuthRequest, AuthResponse, RegisterRequest/Response) are used to decouple API payloads from persistence entities.

## Security

- JWT authentication for stateless APIs
- Passwords should be stored hashed (project uses a PasswordEncoder in the security config)
- Protect sensitive configuration (JWT secret)

## Tests

Run unit and integration tests with Maven:

```powershell
.\mvnw.cmd test
```

Add tests when adding new behavior. The project already contains a minimal test harness under `src/test/java`.

## Deployment

Packaging and running a jar:

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target/*.jar
```

Containerization: create a Dockerfile (not included) or use your preferred CI to build and deploy.

Simple `docker-compose` example to run Postgres and the app together (for local testing):

```yaml
version: '3.8'
services:
  db:
    image: postgres:15
    environment:
      POSTGRES_USER: taskpilot
      POSTGRES_PASSWORD: secret
      POSTGRES_DB: taskpilot
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data

  app:
    build: .
    environment:
      DB_HOST: db
      DB_PORT: 5432
      DB_NAME: taskpilot
      DB_USER: taskpilot
      DB_PASSWORD: secret
      JWT_SECRET: replace-me
    ports:
      - "8080:8080"
    depends_on:
      - db
    networks:
      - taskpilot-net

volumes:
  pgdata:

networks:
  taskpilot-net:
```

Note: For production, use a managed Postgres service, persistent storage, and a migration tool such as Flyway or Liquibase instead of `hibernate.ddl-auto=update`.

## Contributing

- Fork the repo, create a feature branch, add tests, and open a pull request.
- Keep changes small and focused. Describe the rationale in the PR.

Developer notes:

- Follow the existing layered structure. Add unit tests to service classes and controller integration tests for public endpoints.
- Use environment variables for secrets and DB credentials.

## Related projects

- Agent & RAG service (Python + LangChain + vector DB) — implemented in a separate repository. This backend is intended to be used by that agent for automated task creation, retrieval and orchestration. Mention and link to the Python repo in the project description or docs.

## License

This repository does not include a license file by default. Add a `LICENSE` to indicate the terms you want for public use (for example, MIT).

## Contact

For questions or collaboration, open an issue or PR in this repository.

---

Happy hacking — keep the backend small, secure, and well-tested.
