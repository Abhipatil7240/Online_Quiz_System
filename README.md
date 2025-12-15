# Pro Quiz App (Online Quiz System)

A production-ready full-stack quiz application built with Java 17 and Spring Boot. Users can take a multiple-choice quiz via a polished Thymeleaf UI or integrate with the documented REST API.

## Tech Stack
- **Backend:** Java 17, Spring Boot (Web, Data JPA, Validation, Security)
- **Frontend:** Thymeleaf, HTML, CSS (responsive custom styling)
- **Database:** H2 (default), MySQL (dev/prod via profiles)
- **API Docs:** Springdoc OpenAPI + Swagger UI (Basic Auth)
- **Build Tool:** Maven
- **Containerization:** Docker (multi-stage build)

## Features
- Dynamic fetching of quiz questions from a database
- Interactive, responsive UI (Thymeleaf + CSS)
- Real-time score calculation and results dashboard with progress bar
- REST API documented with Swagger UI (Basic Auth protected)
- DTO contracts decoupled from entities (no right answer leaked)
- Global exception handling with custom error page
- Profile-based configuration (H2 default, MySQL for dev/prod)
- Structured JSON logging for observability

## Architecture & Packages
- `com.abhishek.proquizapp.ProQuizAppApplication` (main app)
- `com.abhishek.proquizapp.entity` (JPA entities)
- `com.abhishek.proquizapp.repository` (Spring Data JPA repositories)
- `com.abhishek.proquizapp.dto` (API contracts as Java records)
- `com.abhishek.proquizapp.service` (session-scoped business logic)
- `com.abhishek.proquizapp.controller` (Thymeleaf MVC)
- `com.abhishek.proquizapp.controller.api` (REST API, Swagger-annotated)
- `com.abhishek.proquizapp.exception` (global exception handling)
- `com.abhishek.proquizapp.config` (OpenAPI + Security configuration)

## Getting Started

### Run Locally (default profile: H2)
```bash
mvn spring-boot:run
# App:        http://localhost:8080
# Swagger:    http://localhost:8080/swagger-ui.html
# H2 Console: http://localhost:8080/h2-console (JDBC: jdbc:h2:mem:quiz_db)
```

### Run with MySQL (dev profile)
Prerequisites:
- Create DB: `CREATE DATABASE quiz_app_db_dev;`
- Optional env vars: `DEV_DB_USER` (default `root`), `DEV_DB_PASS` (default empty)

Run:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
# or: mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dspring.profiles.active=dev"
```

Auth for `/api/**` in dev profile:
- Username: `devuser`
- Password: `devpass`

### Swagger UI
- Open: `http://localhost:8080/swagger-ui.html`
- Click "Authorize" and use the Basic Auth credentials above (dev profile) to try the endpoints.

### Example API Calls (dev profile)
```bash
# Start quiz
curl -u devuser:devpass -X POST http://localhost:8080/api/quiz/start

# Get current question
curl -u devuser:devpass http://localhost:8080/api/quiz/current

# Submit answer (form)
curl -u devuser:devpass -X POST \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "questionId=1&answer=Option%201" \
  http://localhost:8080/api/quiz/submit
```

## Docker
Build:
```bash
docker build -t pro-quiz-app .
```

Run (prod profile + MySQL):
```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_URL="jdbc:mysql://<host>:3306/<db>" \
  -e DB_USER="<user>" \
  -e DB_PASS="<pass>" \
  pro-quiz-app
```

Run (dev profile):
```bash
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev pro-quiz-app
```

## Security
- `/api/**` requires Basic Auth. UI routes and Swagger are permitted.
- Swagger is configured with a Basic Auth scheme; click Authorize in the UI.

## Logging
Structured JSON logs are enabled for console output to support ingestion by log aggregators.

## License
MIT
