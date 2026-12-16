# MyRoutine Phase 2 — Delivery Status

**Status:** Implemented and running locally; core test suites and PostgreSQL smoke checks pass. Manual phone acceptance and optional provider setup remain.
**Branch:** `appmod/java-upgrade-20261215224742`

## Delivered

- Responsive React, TypeScript, and Vite web application with account registration/sign-in, onboarding, dashboard, trackers, profile/settings, analytics, calendar, and notifications.
- Spring Boot REST API with stateless HTTP Basic authentication, owner-scoped records, PostgreSQL, and additive Flyway migrations through V15.
- Nutrition: manual/custom foods, fiber, provider search, barcode lookup, favorites, recents, recipes/saved meals, and copy-day.
- Workouts: active lifecycle and resume, exercise catalog, templates, previous performance, records, and volume endpoints.
- Analytics for weight, nutrition, water, workouts, habits, routine, and goals; persisted reminder notifications/preferences; calendar events and ICS export.
- Docker Compose local setup. PostgreSQL remains private to the Compose network; backend is loopback-bound and Vite proxies API requests.

## Verification

- Backend: `./mvnw clean test` — 23 tests passed, 0 failures/errors. H2 integration coverage includes onboarding, analytics, notification preferences, workout lifecycle, nutrition copy-day/recipes, and calendar/ICS.
- Frontend: `npm run build`, `npm run lint`, and `npm test` passed; 3 frontend tests.
- Local PostgreSQL: migrations V1–V15 applied; backend health is `UP`. Registration and authenticated account, dashboard, analytics, calendar/ICS, onboarding, notification preferences, and workout-template API smoke checks passed.
- Phone URL currently serving: `http://10.0.0.10:5173` (phone and computer must use the same Wi-Fi; IP can change). Reloading the page returns to sign-in because credentials remain in memory.

## Remaining limits

- The user still needs to perform hands-on phone acceptance; no real-device session can be simulated here. Automated Playwright E2E and axe/WCAG audits are not configured.
- USDA text search requires `USDA_API_KEY`; without it, the endpoint intentionally reports unavailable and manual food logging still works. Open Food Facts barcode lookup requires network/catalog availability. There is no camera-scanning UI.
- Browser notifications are polled while the notifications view is open; alerts do not continue after closing the app. SMTP email requires valid user-provided settings; push and SMS are not implemented.
- Several advanced interactions are API-only or simplified in the UI (for example visual PR/volume charts and editing saved workout templates). Review `docs/PHASE2_API_CONTRACTS.md` for route details.
- The frontend dependency audit reported 6 findings (3 moderate, 1 high, 2 critical). No automatic dependency upgrades were applied.

## Local start

From the repository root:

```sh
docker compose up -d --build
cd frontend && npm run dev -- --host 0.0.0.0
```

Open Vite's **Network** URL from the phone on the same Wi-Fi. Stop the frontend with Ctrl+C; `docker compose down` stops services and preserves the database volume.

No commit or push was performed as part of this completion pass.
