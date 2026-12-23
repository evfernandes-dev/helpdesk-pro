# Help Desk Pro

[![build](https://github.com/evfernandes-dev/helpdesk-pro/actions/workflows/ci.yml/badge.svg)](https://github.com/evfernandes-dev/helpdesk-pro/actions/workflows/ci.yml)

Support ticket REST API with role-based access and a simple web page.

## Stack

`Java 21` · `Spring Boot 3.4` · `Spring Security` · `Spring Data JPA` · `MySQL 8` · `springdoc OpenAPI` · `JUnit 5` · `Mockito` · `Docker`

## Design decisions

- **HTTP Basic, stateless, BCrypt.** `USER` creates, lists and updates tickets; only `ADMIN` deletes. 401 and 403 come back as JSON.
- **Tickets have no owner.** Any `USER` can read and edit every ticket, including the ones opened by other people.
- **No default passwords.** The app refuses to start if `APP_USER_PASSWORD` or `APP_ADMIN_PASSWORD` is missing, shorter than 12 characters, or the same for both roles.
- **DTOs in and out.** The JPA entity is never bound to the request body, so a client cannot set `id`, `status` or dates on create.
- **Paginated listing**, newest first, page size capped at 100.
- **Closing a ticket stamps `dataFechamento`**; reopening clears it.
- **Hibernate never changes the database.** `schema.sql` creates the table if it does not exist and `ddl-auto=validate` checks it on startup.

## Run with Docker

```powershell
Copy-Item .env.example .env
# edit .env: set APP_USER_PASSWORD and APP_ADMIN_PASSWORD (12+ characters)
docker compose up --build -d
```

- Web page: http://localhost:8080 (log in as `user` or `admin` with the passwords you set)
- Swagger UI: http://localhost:8080/swagger-ui.html (public; use **Authorize** to call the endpoints)

## Run locally

Requirements: Java 21 and MySQL 8.

1. Create the `helpdesk_pro` database.
2. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_USER_PASSWORD` and `APP_ADMIN_PASSWORD`.
3. Start the app:

```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| `GET` | `/chamados?status=&pagina=0&tamanho=20` | USER, ADMIN | Paginated list, optional status filter |
| `GET` | `/chamados/{id}` | USER, ADMIN | One ticket |
| `POST` | `/chamados` | USER, ADMIN | Create (`{"titulo": "...", "descricao": "..."}`), always `ABERTO` |
| `PUT` | `/chamados/{id}` | USER, ADMIN | Partial update of title, description or status |
| `PATCH` | `/chamados/{id}/status?status=FECHADO` | USER, ADMIN | Change status |
| `DELETE` | `/chamados/{id}` | ADMIN | Delete |

Status values: `ABERTO`, `EM_ANDAMENTO`, `FECHADO`.

## Tests

```powershell
.\mvnw.cmd test
```

| Layer | What it covers |
|---|---|
| Unit (Mockito) | Status rules, closing date, pagination limits |
| Web + security (`@WebMvcTest`) | 401 without credentials, 403 for `USER` on delete, DTO ignores `id`/`status` on create, validation messages |
| Config | Startup refuses missing, short or repeated passwords |

## Known limits

Study project. Users live in memory (two fixed accounts). `schema.sql` creates the table when it is missing and Hibernate only validates it, so changing a column in an existing database is a manual step. Next steps: users in the database with JWT, versioned migrations and integration tests on MySQL.

## License

MIT. See [LICENSE](LICENSE).
