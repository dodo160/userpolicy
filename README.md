# User Policy

User Policy is a REST API for managing users and rules. Each user has a policy. It is a list of IDs of the rules that match the user. A rule can check the user's age, email domain, or organization unit.

## Start the application

You need Docker with Docker Compose. Open a terminal in the project folder and run:

```powershell
docker compose up -d --build
```

This starts the application, MySQL, and ActiveMQ. Flyway creates the database tables on the first start.

- [Swagger UI](http://localhost:8080/swagger-ui/index.html) lets you try the API.
- [OpenAPI JSON](http://localhost:8080/v3/api-docs) describes the API.
- [GET /user](http://localhost:8080/user) lists users.
- [GET /rule](http://localhost:8080/rule) lists rules.

Use these commands to check the services and read the application logs:

```powershell
docker compose ps
docker compose logs -f app
```

## Stop the application

```powershell
docker compose down
```

MySQL data stays in a Docker volume and is available the next time you start the application.

## Run with a debugger

Use the debug Compose file to start the application with a Java debugger. Connect your IDE to `localhost:5005`.

```powershell
docker compose -f docker-compose.yml -f docker-compose.debug.yml up -d --build
```

To stop this setup, run:

```powershell
docker compose -f docker-compose.yml -f docker-compose.debug.yml down
```

## Run the tests

The project includes unit tests (`*Test`) and MySQL integration tests (`*IT`). Run the Maven Wrapper commands from the project folder with JDK 25.

On Windows, run `./mvnw.cmd test` for unit tests or `./mvnw.cmd verify` for the full suite. On macOS or Linux, run `./mvnw test` or `./mvnw verify`.

Integration tests require Docker to be running. Testcontainers starts MySQL automatically, so you can run the full suite without starting the application with Docker Compose.

## How it works

The `/user` and `/rule` endpoints let you read, create, update, and delete records. The application stores these records in MySQL.

When you create or update a user, the application checks the rules and updates that user's policy. When you add, change, or delete a rule, the application sends a message to ActiveMQ. It then reads the message and checks the rules again for all users.

## Technologies

- Java 25 and Spring Boot 4.2 for the application and REST API
- Spring Data JPA and MySQL for data storage
- Flyway for database changes and sample data
- ActiveMQ Classic and JMS for messages
- MapStruct for converting data between the API and the application
- springdoc-openapi and Swagger UI for API documentation
- Maven and Docker Compose for building and running the project
