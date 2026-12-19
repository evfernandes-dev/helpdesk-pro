# Help Desk

Small support ticket app with a REST API and a simple web page.

## Stack

Java 21 · Spring Boot 3.4 · Spring Security · Spring Data JPA · MySQL 8 · Maven · JUnit 5 · Docker

## Run with Docker

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

Before starting, set `APP_USER_PASSWORD` and `APP_ADMIN_PASSWORD` in `.env` (at least 12 characters each, and different from each other). There are no default passwords: the app refuses to start without them.

Open http://localhost:8080 and log in as `user` or `admin` with the passwords you set.

## Run locally

Requirements: Java 21, Maven and MySQL 8.

1. Create the `helpdesk_pro` database.
2. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_USER_PASSWORD` and `APP_ADMIN_PASSWORD`.
3. Start the app:

```powershell
mvn spring-boot:run
```

## Endpoints

`GET/POST /chamados`, `GET/PUT/DELETE /chamados/{id}`, `PATCH /chamados/{id}/status`

## Tests

```powershell
mvn test
```

Study project. Not production ready.

## License

MIT. See [LICENSE](LICENSE).
