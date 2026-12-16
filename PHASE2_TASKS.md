# MyRoutine Phase 2 — Shared Task Tracker

**Status:** Approved — Wave 1 implementation in progress  
**Repository:** https://github.com/Sasank2/MyRoutine/  
**Branch observed:** `appmod/java-upgrade-20261215224742`  
**Constraints:** No AI, no cloud deployment, no CI/CD, no destructive migrations, no commits/pushes without approval, no placeholder UI, preserve Phase 1 behavior.

## 1. Verified baseline

### Completed and reusable

- Spring Boot 4.2 / Java 21 modular monolith with feature packages.
- PostgreSQL + Flyway V1–V9; Hibernate schema validation.
- Registration, BCrypt, stateless HTTP Basic authentication, owner-scoped data access.
- Account and fitness-profile APIs, including time zone and nutrition/water targets.
- Weight, manual food, water, workout, habit, daily activity/productivity, reminder, and dashboard APIs.
- Workouts already support multiple muscle groups, ordered exercises, individual sets, cardio duration/distance, history, and exercise progress.
- Reminder recurrence/time-zone calculation and due-event extension point.
- DTO validation, centralized exception handling, OpenAPI/Swagger, Docker Compose.
- **Baseline verification:** `./mvnw -f backend/pom.xml test` — 16 tests, 0 failures/errors; Flyway V1–V9 applied successfully on H2.

### Missing or partial

- No `frontend/`, `package.json`, React/Vite/Tailwind scaffold, or frontend tests.
- No CORS configuration for a separate Vite origin.
- Nutrition is manual-only; no fiber field, external food provider, reusable foods, recipes, meals, favorites, recents, or meal-copy API.
- Workout persistence has no explicit in-progress/completed lifecycle, active-session lookup, exercise catalog, custom exercises, templates, or PR/volume analytics.
- No analytics API/query layer.
- Reminder due events have no persistence/delivery listener: no in-app notification center, browser delivery support, preferences, email, or calendar integration.
- No frontend E2E tests or full API authorization/pagination test coverage.
- PostgreSQL Compose/runtime and legacy-database migration remain unverified.
- Existing exercise-progress implementation loads all user workouts in memory; analytics must not copy that pattern.
- Existing workout update replaces the full exercise/set graph; autosave needs careful concurrency/idempotency handling.
- Verified sleep defect: `DailyActivityResponse` reports elapsed wake-to-bed time as sleep (07:00→23:00 = 16h); must be corrected before sleep analytics.

## 2. Architecture and ownership decisions

1. **Preserve the modular monolith and existing API paths.** Extend additively; do not rewrite working modules.
2. **Frontend root:** `frontend/`, owned by `frontenddeveloper`. Backend root remains `backend/`, owned by `backenddeveloper`.
3. **Contract-first:** Backend publishes OpenAPI-compatible request/response/error contracts before dependent UI work. Frontend must not invent endpoints.
4. **Auth decision gate (lead recommendation):** Preserve HTTP Basic for Phase 2 to avoid an unnecessary auth rewrite. Add CORS for configured local origins, stable JSON 401 responses, and a lightweight `GET /api/v1/users/me` session check (already exists). Frontend keeps credentials in memory only; reload requires login unless a persistent session is explicitly approved. Persistent browser login requires a separate opaque HttpOnly/Secure/SameSite cookie or token design. No passwords or Basic tokens in localStorage.
5. **Nutrition provider decision gate:** Backend performs a short provider spike. Default candidate is USDA FoodData Central (server-side API key, nutrient/serving data); Open Food Facts is the candidate for barcode coverage. Provider selection must document rate limits, attribution, nutrient/serving normalization, barcode support, and failure behavior before implementation.
6. **Frontend architecture (audit complete):** Vite + React + TypeScript + Tailwind in `frontend/`; TanStack Query for server state, React Router, React Hook Form + Zod, Recharts, date-fns, Vitest/RTL, Playwright and axe. Native fetch API wrapper; no Redux/Axios/component-suite dependency. Feature-based routes with lazy loading and URL-held dates/ranges.
7. **Frontend design language:** “Quiet momentum” — warm neutral surfaces, emerald/lime primary, semantic status/chart tokens, light/dark/system themes, accessible reusable primitives, responsive sidebar/drawer, WCAG 2.2 AA, reduced motion, chart table alternatives and 320/375/768/1024/1440px coverage. Only theme/sidebar preferences use local storage.
8. **Date correctness:** Date-only values remain calendar strings, never UTC-parsed dates. Use the profile IANA zone for today, daily boundaries and analytics; serialize timestamps with offsets; include DST tests.
9. **Time:** Persist instants in UTC; derive user-local days from `fitness_profiles.time_zone`. Analytics ranges use the same profile zone.
10. **Analytics:** Query persisted data with bounded date ranges and database aggregation/projection. No hardcoded chart data and no unbounded in-memory history scans.
11. **Notifications:** Persist in-app notifications from the existing due-reminder event. Browser notifications poll unread/due items while the app is open. Email is environment-configured and disabled cleanly when SMTP is absent; expose channel capabilities to the UI.
12. **Calendar:** Implement an in-app calendar and standards-based ICS export. Google Calendar UI is only exposed if a real configured integration exists; no dead buttons.
13. **File ownership:** Agents may edit only their owned roots plus explicitly assigned shared docs. Lead owns this tracker, contract reconciliation, integration review, and final verification.
14. **Testing:** No feature is complete until implementation, integration, and relevant tests pass. Test fixtures/MSW may be used in tests only, never as runtime application data.

## 3. Proposed contract map

All paths are under `/api/v1`; existing endpoints remain compatible. Final DTO fields/status codes are frozen in P2-001 before dependent implementation.

| Area | Contract additions/changes |
|---|---|
| Platform | CORS for configured frontend origins; consistent `{error, fields?}` errors; pagination envelope where lists are paged |
| Nutrition | `GET /foods/search?q=&page=&size=`; `GET /foods/{providerFoodId}`; `GET /foods/barcode/{barcode}`; `POST /foods/manual`; `GET/POST/PUT/DELETE /recipes`; `GET/POST/PUT/DELETE /saved-meals`; `GET/PUT/DELETE /food-favorites/{id}`; `GET /foods/recent`; `POST /food-entries/copy-day`; extend day summary with fiber and all targets/remaining |
| Workouts | `POST /workouts/start`; `GET /workouts/active`; `PATCH /workouts/{id}/progress`; `POST /workouts/{id}/complete`; `GET /workouts/{id}/previous-performance`; `GET/POST/PUT/DELETE /exercises`; `GET/POST/PUT/DELETE /workout-templates`; `POST /workout-templates/{id}/start`; `GET /workouts/records`; `GET /workouts/volume`; existing history gains filters/pagination |
| Analytics | `GET /analytics/weight`, `/nutrition`, `/water`, `/workouts`, `/habits`, `/routine`, `/goals`; common `startDate`, `endDate`, `bucket=DAY|WEEK|MONTH`; bounded custom ranges; response includes series plus summary/targets |
| Notifications | `GET /notifications?unreadOnly=&page=&size=`; `GET /notifications/unread-count`; `PATCH /notifications/{id}/read`; `POST /notifications/read-all`; `DELETE /notifications/{id}`; `GET/PUT /notification-preferences` |
| Calendar | `GET /calendar/events?startDate=&endDate=`; `GET /calendar/export.ics?startDate=&endDate=`; optional provider capability endpoint for configured integrations |
| Goals/settings | Extend existing fitness profile only where required for macro/fiber targets and notification/onboarding preferences; avoid duplicate profile models |

## 4. Task breakdown, assignments, and dependencies

Status values: `PLANNED`, `READY`, `IN_PROGRESS`, `BLOCKED`, `IN_REVIEW`, `VERIFIED`.  
“Files” below are planned ownership scopes, not completed changes. Test results remain `Not run` until executed.

### Lead / contract / integration

| ID | Feature | Agent | Dependencies | Status | Files / scope | Tests / blockers |
|---|---|---|---|---|---|---|
| P2-000 | Shared tracker and ownership boundaries | techlead | None | VERIFIED | `PHASE2_TASKS.md` | Tracker created and maintained |
| P2-001 | Freeze API/error/pagination/date-range contracts | techlead | Agent audits | VERIFIED | `docs/PHASE2_API_CONTRACTS.md` | Approved baseline; changes require protocol |
| P2-002 | Resolve auth-session and nutrition-provider decisions | techlead | P2-001, backend spike | IN_PROGRESS | Contract docs, env example review | Basic auth approved; provider research in progress |
| P2-090 | Cross-module integration review and contract drift fixes | techlead | All feature tasks | PLANNED | Integration wiring/docs only unless delegated | Full regression; no direct feature ownership |
| P2-091 | Local end-to-end acceptance and final report | techlead | P2-090 | PLANNED | Runbooks/verification evidence | Backend + frontend + E2E must pass |

### Backend developer

| ID | Feature | Agent | Dependencies | Status | Planned files / scope | Tests / blockers |
|---|---|---|---|---|---|---|
| P2-BE-001 | Local CORS, JSON 401, password byte validation, OpenAPI security | backenddeveloper | P2-001 | IN_PROGRESS | `common/config`, security, user validation/tests | Run `run-1797381580745-4`; tests pending |
| P2-BE-002 | Nutrition provider spike and normalized provider client | backenddeveloper | P2-002 | IN_PROGRESS | Provider research/report; mocked tests only | USDA/OFF official docs; no real-API tests |
| P2-BE-013 | Onboarding state, dashboard enrichment, sleep calculation correction | backenddeveloper | P2-BE-001 | IN_PROGRESS | user/onboarding, dashboard, routine modules + V10+ | Run `run-1797381580745-4`; sleep regression tests required |
| P2-BE-003 | Food catalog, barcode, fiber and nutrient normalization | backenddeveloper | P2-BE-002, V10+ migration | PLANNED | nutrition entities/DTOs/repos/service/controller | Unit + MockMvc + migration tests |
| P2-BE-004 | Manual foods, recipes, saved meals, favorites, recents, copy-day | backenddeveloper | P2-BE-003 | PLANNED | nutrition module + additive migrations | Ownership, validation, calculation, copy tests |
| P2-BE-005 | Workout lifecycle, autosave/resume, active lookup | backenddeveloper | P2-001, additive migration | PLANNED | workout module | State transition, idempotency, ownership tests |
| P2-BE-006 | Exercise library and custom exercises | backenddeveloper | P2-BE-005 | PLANNED | workout module + seed migration | Filter/CRUD/ownership tests |
| P2-BE-007 | Templates, previous performance, PRs, volume, cardio/history | backenddeveloper | P2-BE-005, P2-BE-006 | PLANNED | workout module + migrations | Calculation/query/pagination tests |
| P2-BE-008 | Analytics projections and bounded range APIs | backenddeveloper | P2-BE-003/005; existing trackers | PLANNED | new `analytics/` module + repository queries | Aggregation, zone, range, empty-data tests |
| P2-BE-009 | Notification persistence, due-event listener, read/preferences APIs | backenddeveloper | P2-001, additive migration | PLANNED | reminder/notification modules | Dispatch, dedupe, ownership, preference tests |
| P2-BE-010 | Optional SMTP email reminders and capability reporting | backenddeveloper | P2-BE-009 | PLANNED | notification/mail config | Mock mail sender; disabled-without-SMTP test |
| P2-BE-011 | Calendar aggregation and ICS export | backenddeveloper | P2-BE-009 | PLANNED | new `calendar/` module | Range, escaping, auth, content-type tests |
| P2-BE-012 | Backend integration, authorization, persistence regression suite | backenddeveloper | P2-BE-001…011 | PLANNED | `backend/src/test/` | Full `./mvnw clean test`; report exact results |

### Frontend developer

| ID | Feature | Agent | Dependencies | Status | Planned files / scope | Tests / blockers |
|---|---|---|---|---|---|---|
| P2-FE-001 | Vite React TS Tailwind scaffold, test/lint/build tooling | frontenddeveloper | P2-001 | VERIFIED | `frontend/` foundation | `npm run build`, `npm run lint`, `npm test` pass |
| P2-FE-002 | Design tokens, themes, accessible UI primitives | frontenddeveloper | P2-FE-001 | IN_PROGRESS | `frontend/src/components`, styles | Responsive light/dark styles and tracker forms; accessibility audit pending |
| P2-FE-003 | API client, auth flow, route guards, error/loading states | frontenddeveloper | P2-FE-001, P2-BE-001, auth decision | IN_PROGRESS | `frontend/src/lib`, auth routes | Basic auth, API client, session-expiration and error states; E2E coverage pending |
| P2-FE-004 | App shell, collapsible sidebar, mobile navigation | frontenddeveloper | P2-FE-002/003 | IN_PROGRESS | layout/navigation | Responsive shell and mobile navigation implemented; device acceptance pending |
| P2-FE-005 | Registration, login, onboarding, profile/settings | frontenddeveloper | P2-FE-003/004 | IN_PROGRESS | auth/onboarding/settings features | Registration/login, optional profile onboarding, profile/account edits and account deletion implemented; mobile acceptance pending |
| P2-FE-006 | Daily dashboard and daily routine/productivity | frontenddeveloper | P2-FE-004; existing APIs | IN_PROGRESS | dashboard/routine features | Dashboard, wake/bedtime, notes and productivity session entry implemented; analytics/history pending |
| P2-FE-007 | Weight and water tracking | frontenddeveloper | P2-FE-004; existing APIs | IN_PROGRESS | weight/water features | Weight history/summary and water add/delete implemented; edit and broader range controls pending |
| P2-FE-008 | Habit tracking and history | frontenddeveloper | P2-FE-004; existing APIs | IN_PROGRESS | habits feature | Create, schedule, complete/uncomplete, delete implemented; streak/history views pending |
| P2-FE-009 | Nutrition search, logging, recipes, favorites, recents, copy-day | frontenddeveloper | P2-FE-004, P2-BE-003/004 | IN_PROGRESS | nutrition feature | Manual food logging and delete implemented; provider search, recipes, favorites and copy-day pending |
| P2-FE-010 | Live workout, exercise library, templates, history/PRs/volume | frontenddeveloper | P2-FE-004, P2-BE-005/006/007 | IN_PROGRESS | workout feature | Manual multi-exercise/set logging implemented; lifecycle, timer, catalog, templates and analytics pending |
| P2-FE-011 | Analytics dashboard and custom ranges | frontenddeveloper | P2-FE-004, P2-BE-008 | PLANNED | analytics feature + chart components | Actual-data, range, empty-state, responsive tests |
| P2-FE-012 | Calendar, reminders, notification center/preferences, browser notifications | frontenddeveloper | P2-FE-004, P2-BE-009/010/011 | IN_PROGRESS | calendar/reminders/notifications features | Reminder CRUD implemented; calendar, notification center, preferences and browser notifications pending |
| P2-FE-013 | Frontend unit/integration/E2E and responsive acceptance | frontenddeveloper | P2-FE-005…012 | PLANNED | `frontend/src/**/*.test`, `frontend/e2e` | Vitest/RTL + Playwright; real backend E2E |

### Frontend implementation progress

- P2-FE-001 foundation scaffold is present in `frontend/` (Vite, React, TypeScript, Tailwind, Vitest); `npm run build`, `npm run lint`, and `npm test` pass after repairing malformed initial test files.
- P2-FE-002 initial visual system and responsive styles are implemented in `frontend/src/index.css`; theme toggle supports light/dark.
- P2-FE-003 initial auth slice: registration and Basic-auth session check/login, logout, session-expiration handling, and in-memory credentials. Reload intentionally requires sign-in per the approved auth contract.
- P2-FE-004 includes responsive navigation and tracker destinations for Overview, Daily routine, Nutrition, Workouts, Weight, Hydration, Habits, Reminders and Settings.
- P2-FE-005 includes registration/login, optional profile onboarding, fitness profile edits, and account settings.
- Daily routine, water, weight, habits, manual food logging, workout logging, and reminder CRUD connect to existing API endpoints. Nutrition providers/recipes, workout lifecycle and analytics, calendar, notifications, and dedicated analytics pages remain incomplete.
- Mobile testing is available on the same Wi-Fi using the Vite Network URL. The backend smoke journey exercised registration, profile creation, water/weight/habit/workout logging, and dashboard retrieval. Device-specific acceptance and accessibility review remain pending.
- Vitest covers auth mode/password visibility and the mocked login-to-dashboard flow; full E2E, accessibility automation, and responsive device acceptance remain pending.
- `npm install` reported 6 dependency audit findings (3 moderate, 1 high, 2 critical); no automatic dependency upgrades were applied.

## 5. Execution order

1. **Wave 0 — contracts:** P2-000/001, agent audits, auth/provider decisions. No feature implementation before approval.
2. **Wave 1 — parallel foundations:** P2-BE-001 and P2-FE-001/002/003; frontend uses typed contract fixtures only in tests.
3. **Wave 2 — independent vertical slices:** P2-FE-004…008 against existing APIs while backend implements P2-BE-002…011 in dependency order.
4. **Wave 3 — dependent UI:** P2-FE-009 after nutrition contracts; P2-FE-010 after workout contracts; P2-FE-011 after analytics; P2-FE-012 after notification/calendar contracts.
5. **Wave 4 — integration:** P2-BE-012, P2-FE-013, P2-090/091. Run backend tests, frontend lint/unit/build, Playwright E2E, PostgreSQL migration/runtime checks, and manual responsive/accessibility checks.

## 6. Delegation and progress log

- `backenddeveloper` — assignment delivered via `launch_agent`, run `run-1797380636199-1`; read-only audit launched successfully; final report pending.
- `frontenddeveloper` — assignment delivered via `launch_agent`, run `run-1797380735944-2`; **audit completed successfully**. Confirmed backend-only baseline, React/TanStack Query architecture, “Quiet momentum” design system, P2-FE dependencies and test matrix. No files changed by the agent.
- Frontend audit added requirements for stable JSON 401 handling, onboarding completion, dashboard IDs/targets/unread counts, versioned workout autosave, notification capabilities, and OpenAPI auth documentation; incorporated into the contract map.
- Implementation assignments will be dispatched only after the user approves this breakdown and the two decision gates are resolved.

## 7. Completion evidence

For each task, update: status, actual files modified, commands/results, integration verification, and blockers. A checked UI or passing unit test alone is insufficient. Final acceptance requires a locally running frontend + backend + PostgreSQL with real persisted data across reloads and user-specific authorization checks.
