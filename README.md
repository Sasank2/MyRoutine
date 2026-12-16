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

The API listens on `http://localhost:8080`; PostgreSQL data is kept in the `postgres_data` volume and is not published to the host network. Flyway applies migrations at application startup. Do not use the example password for a deployed environment.

## Frontend (local development)

The React + TypeScript application is in `frontend/`. It includes session-only sign-in/registration, onboarding, a responsive dashboard, tracker history, manual and provider-assisted food logging, recipes and saved meals, live workouts and templates, analytics, calendar/ICS export, reminders, notifications, and profile settings. Data is stored by the API in PostgreSQL.

```sh
cd frontend
npm install
cp .env.example .env.local
npm run dev
```

Vite listens on `0.0.0.0` for local phone testing. Keep the phone and development computer on the same Wi-Fi network, then open the **Network** URL printed by `npm run dev` on your phone. For this running session, that URL is `http://10.0.0.10:5173`. If macOS asks, allow incoming connections for Node. Vite proxies `/api/v1` to the backend on the development computer at port 8080. The frontend keeps Basic credentials in memory only; a page reload returns to sign-in.

Build and lint from `frontend/` with `npm run build` and `npm run lint`.

USDA FoodData Central text search is server-side and requires `USDA_API_KEY` in the root `.env`; without it, manual logging and saved foods still work. Barcode lookup uses [Open Food Facts](https://openfoodfacts.github.io/documentation/docs/Product-Opener/v3/products/get-api-v3-product-code/); the catalog is community-maintained and distributed under the [Open Database License](https://world.openfoodfacts.org/terms-of-use). Results show the source in the app. Optional email reminders need SMTP values in `.env`; in-app and browser notifications work without SMTP.

## Run locally

From the repository root, copy `.env.example` to `.env` and set a local database password. Then start PostgreSQL and the API together:

```sh
docker compose up -d --build
```

In another terminal, start the web app:

```sh
cd frontend
npm install
npm run dev
```

Use Vite's printed **Network** URL on your phone. PostgreSQL stays private to Docker Compose; the backend is bound to the computer's loopback interface and reached through Vite's proxy. Set `MYROUTINE_API_ORIGIN` in `frontend/.env.local` only if the backend uses a different address or port. Stop Vite with Ctrl+C and services with `docker compose down` (this keeps the database volume).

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
| Nutrition library | `GET /foods/search?q=...`; `GET /foods/barcode/{barcode}`; manual foods at `/foods/manual`; favorites at `/food-favorites`; recent foods at `/foods/recent`; recipes at `/recipes`; saved meals at `/saved-meals`; copy meals with `POST /food-entries/copy-day` |
| Advanced workouts | `POST /workouts/start`; `GET /workouts/active`; progress/complete/cancel routes; exercise library at `/exercises`; templates at `/workout-templates`; history, previous performance, PRs, and volume routes under `/workouts` |
| Analytics | `/analytics/weight`, `/nutrition`, `/water`, `/workouts`, `/habits`, `/routine`, and `/goals` with bounded `startDate`, `endDate`, and optional `bucket` |
| Notifications | `/notifications`, `/notifications/unread-count`, `/notification-preferences` |
| Calendar | `/calendar/events` and `/calendar/export.ics` |
| Onboarding | `GET/PUT /onboarding` |

Dates use ISO `YYYY-MM-DD`. Weight entries accept `KG` or `LB` and are stored in kilograms. Water entries accept `ML`, `LITER`, or `FL_OZ` and are stored in milliliters. Nutrition timestamps require an offset. User-local daily boundaries use the time zone in the fitness profile (UTC until one is set).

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
- Reminder scheduling polls once per minute and emits persisted in-app notifications. Browser alerts are polled while the notification view is open; OS push after closing the app and SMS are not implemented. Optional email delivery requires working SMTP settings. Run one application instance until distributed scheduling/locking is added.
- Request pagination and controller-level authorization tests are still to be added; date-range filters and owner-scoped repository access are implemented.
- USDA FoodData Central search requires a server-side API key. Open Food Facts barcode lookup depends on the external catalog/network. Without these providers, manual nutrition entry, custom foods, favorites and saved meals remain available.
- Automated coverage includes backend H2 integration tests and three frontend tests. PostgreSQL startup and primary routes were smoke-tested locally; automated browser E2E, accessibility automation, and hands-on phone acceptance remain to be completed.
