# MyRoutine

MyRoutine is a Spring Boot REST API for account management and personal fitness, nutrition, water, workout, habit, and productivity tracking.

## Stack and architecture

- Java 21 and Spring Boot 4.2
- PostgreSQL with Flyway migrations; Hibernate validates the migrated schema
- Feature-based modular monolith under `com.myroutine`
- Request/response records keep persistence entities out of API responses
- BCrypt password hashes and stateless HTTP Basic authentication
- OpenAPI and Swagger UI via Springdoc

The account (`users`) table contains identity and login data. Fitness settings live in the one-to-one `fitness_profiles` table. Measurements and activity logs are dated records. See [the ER diagram](docs/ER_DIAGRAM.md) and [TASKS.md](TASKS.md) for the current implementation checklist.

## Run with Docker Compose

Copy `.env.example` to `.env`, replace `DATABASE_PASSWORD` with a local development password, then run:

```sh
docker compose up --build
```

The API listens on `http://localhost:8080`; PostgreSQL data is kept in the `postgres_data` volume. Flyway applies migrations at application startup. Do not use the example password for a deployed environment.

## Run locally

Start the database with `docker compose up -d db`, then from `backend/`:

```sh
DATABASE_URL=jdbc:postgresql://localhost:5432/myroutine \
DATABASE_USERNAME=myroutine \
DATABASE_PASSWORD='your-local-password' \
./mvnw spring-boot:run
```

The app expects PostgreSQL to use the database and user configured in `.env`. For a local process, set `DATABASE_URL` to `localhost` as shown. Credentials are provided through environment variables, not committed configuration.

## Authentication

Register with `POST /api/v1/users`, supplying `firstName`, `lastName`, `email`, and a password of 12–72 characters. Registration returns a user response without the password hash. For protected routes, send HTTP Basic credentials with the registered email and password. The API is stateless; deploy it behind HTTPS so credentials are encrypted in transit.

## API reference

After starting the app:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

All API paths use `/api/v1`.

| Feature | Routes |
| --- | --- |
| Accounts | `POST /users`; `GET /users/me`; `GET /users/{id}` (own account only); `PUT /users/me`; `PUT /users/me/email`; `PUT /users/me/password`; `DELETE /users/me` |
| Fitness profile | `POST /profile`; `GET /profile`; `PUT /profile` |
| Weight | `POST /weight-entries`; `GET /weight-entries?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD&page=0&size=20`; `GET /weight-entries/summary`; `PUT` or `DELETE /weight-entries/{id}` |
| Nutrition | `POST /food-entries`; `GET /food-entries/daily-summary?date=YYYY-MM-DD`; `PUT` or `DELETE /food-entries/{id}` |
| Water | `POST /water-entries`; `GET /water-entries/daily-summary?date=YYYY-MM-DD`; `PUT` or `DELETE /water-entries/{id}` |
| Workouts | `POST /workouts`; `GET /workouts?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD&page=0&size=20`; `GET /workouts/exercise-progress?exerciseName=...`; `PUT` or `DELETE /workouts/{id}` |
| Habits | `POST /habits`; `GET /habits`; `PUT` or `DELETE /habits/{id}`; `POST`/`DELETE /habits/{id}/completions?date=YYYY-MM-DD`; `GET /habits/{id}/history?startDate=...&endDate=...` |
| Daily activity | `PUT`/`GET /daily-activities/{date}`; `GET /daily-activities?startDate=...&endDate=...`; nested productivity-session create/update/delete routes |
| Reminders | `POST /reminders`; `GET /reminders`; `PUT` or `DELETE /reminders/{id}` |
| Dashboard | `GET /dashboard` or `GET /dashboard?date=YYYY-MM-DD` |

Dates use ISO `YYYY-MM-DD`. Weight entries accept `KG` or `LB` and are stored in kilograms. Water entries accept `ML`, `LITER`, or `FL_OZ` and are stored in milliliters. Nutrition entries are manually entered and timestamps require an offset. User-local daily boundaries use the time zone in the fitness profile (UTC until one is set).

An importable sample request collection is in [postman/MyRoutine.postman_collection.json](postman/MyRoutine.postman_collection.json).

## Migrations and existing databases

The migrations create the schema and move the legacy date-of-birth, gender, height, weight, and time-zone columns from `users` into `fitness_profiles`. Before connecting this application to an existing database, take a backup and confirm the legacy `users` table has those columns. Flyway baselines an existing schema at version 1 and then applies the profile migration; a fresh database runs all migrations from V1.

## Tests

Run the complete suite from `backend/`:

```sh
./mvnw clean test
```

The test profile uses an in-memory H2 database and runs the Flyway migrations. PostgreSQL remains the target runtime database.

## Current limits

- HTTP Basic is intentionally simple for the first backend phase; use HTTPS in deployment. A future mobile/web client may replace it with short-lived bearer tokens.
- Reminder scheduling polls once per minute and emits an application event. No push, email, or SMS delivery adapter is configured yet; run one application instance until distributed scheduling/locking is added.
- Request pagination and controller-level authorization tests are still to be added; date-range filters and owner-scoped repository access are implemented.
- Nutrition data is user-entered; no external food database is connected.
