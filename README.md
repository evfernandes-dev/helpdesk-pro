# Help Desk

A Spring Boot web app and REST API for managing support tickets.
Users can open, edit, close and reopen tickets. Only admins can delete them.
The server records the closing time and clears it when a ticket reopens.

## Run with Docker Compose

```sh
cp .env.example .env
# Set local passwords in .env
docker compose up --build
```

Open http://localhost:8080 and sign in with the user or admin credentials
from `.env`. See the [example settings](.env.example) for the variable names.

## Run locally

Use JDK 21, Maven and MySQL 8. Create the `helpdesk_pro` database and set
`SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.
Set `SPRING_DATASOURCE_URL` if MySQL runs outside `localhost:3306`.

```sh
mvn spring-boot:run
```

Run `mvn test` with JDK 21 and Maven. The tests use mocks and run without MySQL.

[Ticket endpoints](src/main/java/com/example/helpdesk/controller/ChamadoController.java)
· [MIT license](LICENSE)
