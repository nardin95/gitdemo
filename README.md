# GitDemo

A Spring Boot application that fetches GitHub user data and their repo data through a simple REST API and aggregates them.

---
## API Endpoints

### `GET /users/{username}`

Fetches aggregated information for a GitHub user.

#### Path Parameters

| Name | Type | Description |
|-----|------|-------------|
| `username` | string | GitHub username (1–39 chars, alphanumeric or `-`) |

#### Query Parameters (Pagination)

| Name | Type | Default | Description |
|------|------|---------|-------------|
| `page` | int | `1` | Page number (must be ≥ 1) |
| `per_page` | int | `30` | Items per page (1–100) |

#### Example Request

```bash
curl "http://localhost:8080/users/octocat?page=1&per_page=10"
```


## Running the App

### Option 1: Docker Compose (recommended)

#### Prerequisites
- Docker Desktop (macOS / Windows) or Docker Engine (Linux)

#### Run

```bash
docker compose up --build
```

- App runs at: `http://localhost:8080`
- Stop with `Ctrl + C`
- Clean up:

```bash
docker compose down
```

### Option 2: Run locally with Gradle

#### Prerequisites
- Java 17 installed

Run the application:

```bash
./gradlew bootRun
```
## Running Tests

Run all tests locally:

```bash
./gradlew test
```

### End-to-End (E2E) Tests
To run E2E tests, set the following environment variable:

```
RUN_E2E=true
```

### Swagger UI
You can explore and test the API using Swagger UI at:

```
http://localhost:8080/swagger-ui/index.html
```

### Linting & Auto-formatting
To automatically fix lint and formatting issues, run:

```
./gradlew spotlessApply
```
