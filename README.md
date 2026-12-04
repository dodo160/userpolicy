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

## Configure users and policies

After starting the application, open [Swagger UI](http://localhost:8080/swagger-ui/index.html). For each request below, expand the operation, select **Try it out**, enter the JSON or path parameter, and select **Execute**.

### 1. Create a user

Send this JSON to `POST /user`. The user’s `name` is the identifier used in the URL. Supply a valid email address, both dates in `yyyy-MM-dd` format, and at least one organization unit.

```json
{
  "name": "tutorial-jdoe",
  "firstName": "John",
  "lastName": "Doe",
  "emailAddress": "jdoe@example.com",
  "birthDate": "2007-09-07",
  "registeredOn": "2024-05-07",
  "organizationUnit": ["Software Development", "Support"]
}
```

The response is `201 Created` and includes the computed `policy` array. The application manages that field, so leave it out of user requests. To edit a user, send the complete user object with the same `name` to `PUT /user`.

### 2. Add policy rules

Each rule requires an `id`, a display `name`, and exactly one condition. Use `POST /rule` for one rule or send this array to `POST /rule/addrules` to add all three at once.

```json
[
  {
    "id": "tutorial-under-18",
    "name": "Under 18 at registration",
    "youngerThan": {"value": 18}
  },
  {
    "id": "tutorial-internal",
    "name": "Internal email",
    "emailDomainIs": {"value": "example.com"}
  },
  {
    "id": "tutorial-developer",
    "name": "Software Development member",
    "isMemberOf": {"value": "Software Development"}
  }
]
```

| Condition | Matching behavior |
| --- | --- |
| `youngerThan` | Age in whole years on `registeredOn` must be strictly below the integer limit. |
| `emailDomainIs` | The email must end in `@` followed by the configured domain, with case ignored. Enter the domain without `@`. Subdomains require their own rule. |
| `isMemberOf` | The configured value must exactly match an entry in `organizationUnit`, including case. |

### 3. Verify and change the assignments

1. Call `GET /user/{id}` with `id` set to `tutorial-jdoe`. On a fresh database, the user’s `policy` array will contain `tutorial-developer`, `tutorial-internal`, and `tutorial-under-18` after the background refresh. The user was 16 on the registration date.
2. Send the original user JSON to `PUT /user` with `organizationUnit` changed to `["Support"]`. The response immediately shows the policy without `tutorial-developer`.
3. Send the complete `tutorial-under-18` rule object to `PUT /rule` with `youngerThan.value` set to `16`. Read the user again after the refresh. The age rule is removed because 16 is equal to the limit.
4. Delete `tutorial-internal` with `DELETE /rule/{id}`. After the refresh, the user’s `policy` is empty on a fresh database.

### API reference

| Operation | Users | Rules |
| --- | --- | --- |
| List | `GET /user` | `GET /rule` |
| Read one | `GET /user/{id}` | `GET /rule/{id}` |
| Create | `POST /user` | `POST /rule` |
| Create in bulk | `POST /user/addusers` | `POST /rule/addrules` |
| Update | `PUT /user` | `PUT /rule` |
| Delete | `DELETE /user/{id}` | `DELETE /rule/{id}` |

Bulk requests accept a non-empty JSON array. Both `POST` and `PUT` save by identifier, so reusing a user’s `name` or a rule’s `id` can update the existing record. Reading or deleting a missing record returns `404 Not Found`.

## How it works

MySQL stores users, rules, and each user’s computed policy. Each rule is evaluated independently. A user’s policy contains every matching rule ID in sorted order, or an empty array when no rule matches.

Creating or updating a user computes their policy before saving and returning the user. Creating, updating, or deleting a rule publishes an ActiveMQ message after the database transaction commits. A background listener then recalculates policies for all users against the current rules. A user read immediately after a rule change can still return the previous assignments. Repeat the read to see the refreshed policy.

## Technologies

- Java 25 and Spring Boot 4.2 for the application and REST API
- Spring Data JPA and MySQL for data storage
- Flyway for database changes and sample data
- ActiveMQ Classic and JMS for messages
- MapStruct for converting data between the API and the application
- springdoc-openapi and Swagger UI for API documentation
- Maven and Docker Compose for building and running the project
