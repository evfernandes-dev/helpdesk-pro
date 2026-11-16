# Help Desk

[![build](https://github.com/evfernandes-dev/helpdesk-pro/actions/workflows/ci.yml/badge.svg)](https://github.com/evfernandes-dev/helpdesk-pro/actions/workflows/ci.yml)

Small support ticket app with a REST API and a built-in web page.
Built with Java 21, Spring Boot 3.4, Spring Data JPA and MySQL.

> Study project. No authentication; not production ready.

## Features

- Create, list, filter, update and delete tickets
- Change only the status with `PATCH /chamados/{id}/status?status=FECHADO`
- Closing a ticket sets the closing date; reopening clears it
- Validation for title and description
- Simple JSON errors, e.g. `{ "erro": "Chamado não encontrado com ID: 99" }`
- Web page at `http://localhost:8080/` to open, filter and manage tickets
- HTTP Basic authentication with `USER` and `ADMIN` roles

## Stack

Java 21, Spring Boot 3.4.5, Spring Security, Spring Data JPA, MySQL 8, Maven, JUnit 5, Mockito, Spring Security Test, Docker Compose and plain HTML/CSS/JS.

## Running

### Docker

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

Open `http://localhost:8080/`. The browser will ask for credentials; see [Security](#security).

```bash
docker compose down
```

### Local

Requirements: Java 21, Maven and MySQL 8.

```sql
CREATE DATABASE helpdesk_pro;
```

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/helpdesk_pro?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo"
$env:SPRING_DATASOURCE_USERNAME = "root"
$env:SPRING_DATASOURCE_PASSWORD = "your_password"
mvn spring-boot:run
```

## Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/chamados` | List tickets, newest first |
| `GET` | `/chamados/{id}` | Fetch a ticket by ID |
| `GET` | `/chamados/status/{status}` | Filter by status, newest first |
| `POST` | `/chamados` | Create a ticket |
| `PUT` | `/chamados/{id}` | Update a ticket |
| `PATCH` | `/chamados/{id}/status?status=FECHADO` | Change only the status |
| `DELETE` | `/chamados/{id}` | Delete a ticket |

Statuses: `ABERTO`, `EM_ANDAMENTO`, `FECHADO`.

```http
POST /chamados
Content-Type: application/json

{
  "titulo": "Erro ao acessar o sistema",
  "descricao": "O usuário recebe erro 500 ao tentar fazer login."
}
```

## Security

Authentication and authorization use Spring Security with **HTTP Basic** and two in-memory users. This is a study setup: there is no user table, registration or password recovery.

### How authentication works

- The client sends the header `Authorization: Basic base64(username:password)` on every request.
- When you open `http://localhost:8080/`, the browser shows its native username/password dialog because the page is protected too. After signing in, the same browser tab sends the credentials automatically on the page's `fetch` requests.
- The server checks the credentials against an in-memory `UserDetailsService`, where passwords are hashed with **BCrypt**.
- There is no session (`SessionCreationPolicy.STATELESS`), no login form, no JWT and no authentication cookie. Every request is authenticated again.
- Role names are `USER` and `ADMIN`; Spring Security stores them internally as `ROLE_USER` and `ROLE_ADMIN`.

### Demo users

These users exist only in memory and are recreated every time the application starts.

| Profile | Default username | Default password | Permissions |
| --- | --- | --- | --- |
| `USER` | `user` | `user123` | list, create, update and change status |
| `ADMIN` | `admin` | `admin123` | everything `USER` can do, plus delete |

### Endpoint permissions

| Method | Path | `USER` | `ADMIN` |
| --- | --- | --- | --- |
| `GET` | `/chamados` | allowed | allowed |
| `GET` | `/chamados/{id}` | allowed | allowed |
| `GET` | `/chamados/status/{status}` | allowed | allowed |
| `POST` | `/chamados` | allowed | allowed |
| `PUT` | `/chamados/{id}` | allowed | allowed |
| `PATCH` | `/chamados/{id}/status` | allowed | allowed |
| `DELETE` | `/chamados/{id}` | **403** | allowed |
| `GET` | `/` and static files | allowed | allowed |

Requests without credentials receive `401 Unauthorized` and a `WWW-Authenticate: Basic` header. Authenticated requests without permission receive `403 Forbidden`. Both cases return JSON:

```json
{ "erro": "Autenticação necessária" }
```

```json
{ "erro": "Acesso negado" }
```

### Configuring credentials

The defaults above are public demo values. Override them with environment variables:

| Variable | Default | Purpose |
| --- | --- | --- |
| `APP_USER_USERNAME` | `user` | `USER` login |
| `APP_USER_PASSWORD` | `user123` | `USER` password |
| `APP_ADMIN_USERNAME` | `admin` | `ADMIN` login |
| `APP_ADMIN_PASSWORD` | `admin123` | `ADMIN` password |

PowerShell example with a local run:

```powershell
$env:APP_USER_USERNAME = "aluno"
$env:APP_USER_PASSWORD = "minha-senha-local"
$env:APP_ADMIN_USERNAME = "professor"
$env:APP_ADMIN_PASSWORD = "outra-senha-local"
mvn spring-boot:run
```

With Docker Compose, put the variables in `.env` (see `.env.example`) and run `docker compose up --build -d`.

### Testing the endpoints

Browser: open `http://localhost:8080/` and use `user`/`user123` or `admin`/`admin123`. The page works exactly as before; the browser handles HTTP Basic for you.

`curl` examples (use `curl.exe` in Windows PowerShell):

```bash
# List tickets as USER
curl -u user:user123 http://localhost:8080/chamados

# Create a ticket as USER
curl -u user:user123 -H "Content-Type: application/json" -d '{"titulo":"Erro no login","descricao":"Não consigo acessar o sistema"}' http://localhost:8080/chamados

# Try to delete as USER -> 403
curl -u user:user123 -X DELETE http://localhost:8080/chamados/1

# Delete as ADMIN -> 204
curl -u admin:admin123 -X DELETE http://localhost:8080/chamados/1

# No credentials -> 401
curl -i http://localhost:8080/chamados
```

### Why CSRF is disabled for `/chamados/**`

`SecurityConfig` ignores CSRF only for `/chamados/**`, where the state-changing endpoints live. The decision is deliberate, not a blanket "disable CSRF":

- The application is stateless: no `JSESSIONID`, no server-side session and no authentication cookie.
- HTTP Basic authenticates with a request header, not with cookies.
- The API consumes JSON (`application/json`). A classic cross-site HTML form cannot produce that content type, and a cross-origin JSON `fetch` would require CORS, which this project does not configure.
- The HTML page and the API share the same origin and use the browser's cached Basic credentials.

This is still a study-level trade-off. Browsers cache Basic credentials and resend them automatically. If you add CORS, cookie-based authentication, HTML form endpoints or file uploads, enable CSRF again (for example with `CookieCsrfTokenRepository`) and send the token from the page.

### Limitations

- In-memory users only: no registration, password recovery, account lockout, audit log or user database.
- Demo credentials in `application.properties`/`.env.example` must never be used in a real deployment.
- HTTP Basic encodes credentials in Base64; it is not encryption. Use HTTPS in production.
- No token expiration, refresh tokens, rate limiting or multi-factor authentication.
- There is no UI to switch users. Use a private browser window or a different browser, or test with `curl`.

## Tests

The suite contains service unit tests (JUnit 5 + Mockito) and security tests (MockMvc + Spring Security Test).

```bash
mvn test
```

## License

MIT. See [LICENSE](LICENSE).
