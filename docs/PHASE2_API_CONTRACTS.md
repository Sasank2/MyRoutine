# Phase 2 API Contracts

**Status:** Approved contract baseline for implementation  
**Prefix:** `/api/v1`  
**Owners:** Backend implements; frontend consumes; tech lead reconciles changes.  
**Rules:** Existing Phase 1 endpoints remain backward-compatible. Any contract change must update this file and be communicated to the other agent before dependent code is written. No runtime mock endpoints or hardcoded application data.

## 1. Common conventions

### Transport and authentication

- Local frontend default origin: `http://localhost:5173`; backend: `http://localhost:8080`.
- CORS allowed origins come from configuration, not `*`; allow `GET,POST,PUT,PATCH,DELETE,OPTIONS`, `Authorization`, and `Content-Type`.
- Authentication remains stateless HTTP Basic for Phase 2. Credentials are held in browser memory only.
- `GET /users/me` is the session-validation endpoint: `200 UserResponse`, `401 {"error":"Unauthorized"}` for missing/invalid credentials.
- Protected endpoints must return JSON errors rather than an HTML login page or browser-specific challenge behavior that breaks the SPA.
- Registration `POST /users` remains public. Swagger/OpenAPI, health, and registration remain public.
- Passwords must be 12–72 characters **and** 12–72 UTF-8 bytes. The frontend mirrors this rule.

### Dates, times, and zones

- Date-only values: ISO `YYYY-MM-DD`; never reinterpret them through UTC parsing.
- Timestamps in requests: ISO offset date-time. Responses may expose `Instant` as ISO UTC; the UI renders in the profile zone.
- User-local day boundaries and analytics use `fitness_profiles.time_zone` (UTC until set).
- Analytics ranges are inclusive `startDate`/`endDate`, bounded to a maximum of 5 years per request.
- `bucket`: `DAY`, `WEEK`, `MONTH`; daily/weekly/monthly/quarterly/yearly presets are frontend range calculations over the same API.

### Errors and pagination

Error shape:

```json
{ "error": "Human-readable message", "fields": { "fieldName": "Validation message" } }
```

`fields` is omitted when empty. Standard statuses: `400` validation/range/state errors, `401` unauthenticated, `403` forbidden, `404` missing or not owned, `409` uniqueness/version/state conflict, `429` provider rate limit, `503` provider unavailable. Provider failures must not prevent manual food entry.

Paged response shape:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

Pages are zero-based, default size 20, maximum 100. Existing weight/workout endpoints may retain their current Spring `Page` JSON during transition, but new endpoints use this shape and the frontend client must normalize both.

## 2. Existing Phase 1 contracts to preserve

The frontend audit verified these route families; request/response records in the backend source are authoritative.

- Users: `POST /users`; `GET /users/me`; `GET /users/{id}` (own only); `PUT /users/me`; `PUT /users/me/email`; `PUT /users/me/password`; `DELETE /users/me`.
- Profile: `POST/GET/PUT /profile`.
- Weight: `POST /weight-entries`; `GET /weight-entries?startDate&endDate&page&size`; `GET /weight-entries/summary?asOf`; `PUT/DELETE /weight-entries/{id}`.
- Manual nutrition: `POST /food-entries`; `PUT/DELETE /food-entries/{id}`; `GET /food-entries/daily-summary?date`.
- Water: `POST /water-entries`; `PUT/DELETE /water-entries/{id}`; `GET /water-entries/daily-summary?date`.
- Workouts: `POST /workouts`; `GET /workouts?startDate&endDate&page&size`; `PUT/DELETE /workouts/{id}`; `GET /workouts/exercise-progress?exerciseName`.
- Habits: `POST /habits`; `GET /habits`; `PUT/DELETE /habits/{id}`; `POST/DELETE /habits/{id}/completions?date`; `GET /habits/{id}/history?startDate&endDate`.
- Routine: `GET/PUT /daily-activities/{date}`; `GET /daily-activities?startDate&endDate`; `POST /daily-activities/{date}/productivity-sessions`; `PUT/DELETE /daily-activities/productivity-sessions/{id}`.
- Reminders: `POST/GET /reminders`; `PUT/DELETE /reminders/{id}`.
- Dashboard: `GET /dashboard?date`.

## 3. Platform/auth/onboarding/dashboard additions

### Onboarding state — P2-BE-013

`GET /onboarding` → `200`:

```json
{ "completed": false, "completedAt": null, "profileExists": false, "timeZone": "UTC" }
```

`PUT /onboarding`:

```json
{ "firstName": "A", "lastName": "B", "dateOfBirth": "1995-01-01", "gender": "FEMALE", "heightCm": 170, "startingWeightKg": 70, "targetWeightKg": 65, "activityLevel": "MODERATELY_ACTIVE", "fitnessGoal": "LOSE_WEIGHT", "dailyCalorieTarget": 2000, "dailyProteinTargetGrams": 140, "dailyWaterTargetMl": 2500, "preferredWeightUnit": "KG", "timeZone": "America/Los_Angeles" }
```

Uses the existing enum values from `FitnessProfileRequest`; all numeric fields are optional except those the UI chooses to require for personalization. Creates/updates the existing fitness profile and marks onboarding complete. Returns `200 OnboardingResponse`, `400` invalid zone/fields. Repeated identical completion is idempotent; conflicting state returns `409`.

### Dashboard response enrichment — P2-BE-013

`GET /dashboard?date=YYYY-MM-DD` retains existing fields and adds:

```json
{
  "timeZone": "America/Los_Angeles",
  "calorieTarget": 2000,
  "proteinTargetGrams": 140,
  "waterTargetMl": 2500,
  "weight": { "entryId": 1, "date": "2026-12-15", "valueKg": 70.2 },
  "habits": [{ "id": 1, "name": "Read", "scheduled": true, "completed": false, "completionId": null }],
  "unreadNotificationCount": 0,
  "activeWorkout": { "id": 10, "startedAt": "2026-12-15T18:00:00Z", "elapsedSeconds": 600 }
}
```

Existing `completedHabits`/`pendingHabits` remain during migration. Empty day returns `200` with zero/null/empty values. Habit IDs are required for direct completion toggles.

### OpenAPI/security baseline — P2-BE-001

Add global Basic security scheme and accurate public-route documentation. Add CORS tests, JSON 401 test, registration byte-length validation tests, and representative cross-user ownership tests.

## 4. Nutrition automation — P2-BE-002/003/004

### Provider strategy

- Research spike compares USDA FoodData Central for search/nutrient/serving data and Open Food Facts for barcode coverage. Record final provider choice, attribution, rate limits, and failure behavior before P2-BE-003.
- Credentials/config stay server-side. `USDA_API_KEY` may be absent in local manual-only mode; provider search returns `503 {"error":"Food provider unavailable"}` without breaking manual entry.
- Normalize calories, protein, carbohydrate, fat, fiber, serving size/unit, provider ID, barcode, and source into backend DTOs. Do not expose provider-specific payloads directly.

### Food search/detail/barcode

`GET /foods/search?q=oatmeal&page=0&size=20` → paged:

```json
{
  "content": [{
    "providerFoodId": "fdc-123",
    "source": "USDA",
    "name": "Oats",
    "brand": null,
    "barcode": null,
    "servings": [{ "id": "100g", "label": "100 g", "amount": 100, "unit": "g", "grams": 100 }],
    "nutrientsPerServing": { "servingId": "100g", "calories": 389, "proteinGrams": 16.9, "carbohydratesGrams": 66.3, "fatGrams": 6.9, "fiberGrams": 10.6 }
  }],
  "page": 0, "size": 20, "totalElements": 1, "totalPages": 1
}
```

`q` is required, trimmed, 2–100 characters. `429` includes a retryable message; `503` is provider-unavailable. Empty search results are `200`.

`GET /foods/{providerFoodId}` → the same food object; unknown ID `404`.

`GET /foods/barcode/{barcode}` → food object; barcode 8–14 digits after normalization; invalid `400`, no match `404`, provider failure `503`.

### Reusable custom foods

`POST /foods/manual` (also `GET/PUT/DELETE /foods/manual/{id}`):

```json
{ "name": "Homemade granola", "brand": null, "servingLabel": "1 cup", "servingGrams": 120, "calories": 450, "proteinGrams": 12, "carbohydratesGrams": 60, "fatGrams": 18, "fiberGrams": 8 }
```

Owner-scoped. `201` create, `200` reads/update, `204` delete; validation `400`, other owner's ID `404`.

### Log entry extensions

Extend `FoodEntryRequest` additively with optional `fiberGrams`, `foodId`, `servingId`, `quantity`, `quantityUnit`. Manual values remain supported. `FoodEntryResponse` includes fiber and optional source references. `NutritionDayResponse` adds `fiberConsumedGrams`, `carbohydratesTargetGrams`, `fatTargetGrams`, `fiberTargetGrams`, and remaining values. Nullable targets mean “not set,” not zero.

### Favorites and recents

- `GET /food-favorites?page&size` → paged food summaries.
- `PUT /food-favorites/{foodId}` → `204`; idempotent favorite create.
- `DELETE /food-favorites/{foodId}` → `204`; idempotent removal.
- `GET /foods/recent?limit=20` → foods derived from the user's persisted food entries, most recent first. No separate hardcoded recent list.

### Recipes and saved meals

Recipe:

```json
{
  "id": 1,
  "name": "Overnight oats",
  "servings": 2,
  "ingredients": [{ "foodId": "manual-1", "servingId": "100g", "quantity": 1, "description": "1 serving" }],
  "nutrientsPerServing": { "calories": 300, "proteinGrams": 15, "carbohydratesGrams": 45, "fatGrams": 7, "fiberGrams": 8 }
}
```

`GET/POST /recipes`, `GET/PUT/DELETE /recipes/{id}`. `POST /recipes/{id}/log` accepts `{mealType,consumedAt,servings}` and creates a normal food entry. Saved meals use the same shape at `/saved-meals`, representing multiple foods as one reusable meal; `POST /saved-meals/{id}/log` accepts `{consumedAt}` and copies all entries. All IDs are owner-scoped; `404` for another owner's data.

### Copy meals/day

`POST /food-entries/copy-day`:

```json
{ "sourceDate": "2026-12-14", "targetDate": "2026-12-15", "mealTypes": ["BREAKFAST", "LUNCH"] }
```

`mealTypes` optional/empty means all meals. Returns `201` with created `FoodEntryResponse` list and target `NutritionDayResponse`. Source/target must differ (`400`). Existing target entries are not deleted; duplicates are avoided by a documented idempotency key or a single transaction that rejects an identical repeated request with `409`. Copying an empty source returns `200` with an empty list and unchanged target.

## 5. Advanced workouts — P2-BE-005/006/007

### Workout lifecycle

Statuses: `IN_PROGRESS`, `COMPLETED`, `CANCELLED`. Existing Phase 1 workouts migrate as `COMPLETED`. Only one active workout per user.

`POST /workouts/start`:

```json
{ "workoutDate": "2026-12-15", "startedAt": "2026-12-15T18:00:00Z", "timeZone": "America/Los_Angeles", "templateId": null }
```

→ `201`:

```json
{ "id": 10, "status": "IN_PROGRESS", "workoutDate": "2026-12-15", "startedAt": "2026-12-15T18:00:00Z", "endedAt": null, "version": 0, "muscleGroups": [], "exercises": [] }
```

`409` when another workout is active.

`GET /workouts/active` → `200` active session or `204` when none.

`PATCH /workouts/{id}/progress` accepts `{version, notes, muscleGroups, exercises}` where exercises contain ordered sets. It replaces only the active workout graph in one transaction and returns the full session with incremented `version`. Autosave is idempotent for the same version; stale version or completed workout returns `409`; another user's ID returns `404`.

`POST /workouts/{id}/complete` accepts `{endedAt, version}` → `200` completed session with duration. `endedAt` must be after start; stale version `409`; invalid state `400`.

`POST /workouts/{id}/cancel` → `204`; owner-scoped, valid only for active sessions.

Existing `POST/PUT /workouts` remains for completed historical entry. Add `status` to responses.

### Exercise library

Exercise:

```json
{ "id": 1, "name": "Barbell Bench Press", "muscleGroup": "CHEST", "equipment": "BARBELL", "custom": false, "cardio": false }
```

- `GET /exercises?muscleGroup=CHEST&q=press&page=0&size=50`
- `POST /exercises` custom exercise `{name,muscleGroup,equipment,cardio}` → `201`
- `PUT/DELETE /exercises/{id}` only custom owner exercises; built-ins read-only (`403` or `409`, documented and tested)
- Seed a useful built-in library via additive migration/startup seed, with multiple exercises per existing `MuscleGroup`.
- Workout exercise entries reference `exerciseId` where available and continue returning `exerciseName` for compatibility.

### Previous performance, PRs, volume, templates

`GET /workouts/{id}/previous-performance` → prior completed sessions for the same exercise IDs/names, ordered newest first, including sets and performed date. Empty `200 []`.

`GET /workouts/records?exerciseId=&startDate&endDate` → per-exercise PRs:

```json
[{ "exerciseId": 1, "exerciseName": "Barbell Bench Press", "maxWeightKg": 100, "maxEstimatedOneRepMaxKg": 112.5, "maxVolumeKg": 2400, "achievedOn": "2026-12-01" }]
```

Estimated 1RM uses Epley `weight * (1 + reps/30)`. Volume is `sum(weightKg * repetitions)` over completed sets. Bodyweight/zero-weight sets may contribute reps but not volume; ties choose the latest achievement. Null/empty data returns `[]`.

`GET /workouts/volume?startDate&endDate&bucket=DAY|WEEK|MONTH&muscleGroup=` → `{startDate,endDate,timeZone,bucket,series:[{periodStart,volumeKg,setCount,workoutCount}],summary:{totalVolumeKg,totalSets,totalWorkouts}}`.

Templates:

- `GET/POST /workout-templates`, `GET/PUT/DELETE /workout-templates/{id}`
- Template body: `{name, muscleGroups, exercises:[{exerciseId, exerciseName, targetSets, targetReps, targetWeightKg, restSeconds, notes}]}`
- `POST /workout-templates/{id}/start` → same response as `/workouts/start`, pre-populated but editable.
- `POST /workouts/{id}/save-as-template` `{name}` → `201`.

## 6. Analytics — P2-BE-008

All endpoints accept `startDate`, `endDate`, optional `bucket` (`DAY|WEEK|MONTH`) and return:

```json
{
  "startDate": "2026-11-16",
  "endDate": "2026-12-15",
  "timeZone": "America/Los_Angeles",
  "bucket": "DAY",
  "series": [{ "periodStart": "2026-12-15", "value": 70.2, "secondaryValue": null, "target": 65 }],
  "summary": {},
  "targets": {}
}
```

Specialized series payloads:

- `/analytics/weight`: weight kg, target kg; summary start/current/change/average.
- `/analytics/nutrition`: calories and macros; summary averages, target-hit counts, macro distribution; supports `nutrient=CALORIES|PROTEIN|CARBS|FAT|FIBER` or returns all in a documented map.
- `/analytics/water`: consumed ml and target; summary average/goal-hit days.
- `/analytics/workouts`: frequency, duration, volume, muscle-group counts, strength series by `exerciseId`; query params `exerciseId`, `muscleGroup`.
- `/analytics/habits`: per-day scheduled/completed counts, habit completion heatmap, current/longest streaks; query `habitId` optional.
- `/analytics/routine`: sleep minutes, wake/bedtime trends, productivity hours.
- `/analytics/goals`: current weight/goal, calorie/protein/water target consistency, workout/habit goal progress.

Use database projections/aggregation where practical, owner scoping in every query, and profile-zone bucketing. Empty ranges return `200` with empty series and meaningful summary zeros/nulls. Invalid/reversed/oversized ranges return `400`. All values derive from persisted user data.

## 7. Notifications and calendar — P2-BE-009/010/011

### Notification persistence/read APIs

Notification:

```json
{ "id": 1, "type": "WORKOUT", "title": "Workout", "message": "Time to train", "createdAt": "2026-12-15T18:00:00Z", "readAt": null, "sourceType": "REMINDER", "sourceId": 3 }
```

- `GET /notifications?unreadOnly=false&page=0&size=20` → paged notifications, newest first.
- `GET /notifications/unread-count` → `{"count": 3}`.
- `PATCH /notifications/{id}/read` → `200` notification.
- `POST /notifications/read-all` → `204`.
- `DELETE /notifications/{id}` → `204`.
- All owner-scoped; missing/other owner's ID `404`.

The existing `ReminderDueEvent` listener persists a notification exactly once per reminder due occurrence. Use a dedupe key (`reminderId` + scheduled fire instant) and test transaction/retry behavior. Event publication still occurs after commit.

### Preferences/capabilities

`GET/PUT /notification-preferences`:

```json
{
  "inAppEnabled": true,
  "browserEnabled": true,
  "emailEnabled": false,
  "workoutReminders": true,
  "mealReminders": true,
  "waterReminders": true,
  "weightReminders": true,
  "habitReminders": true,
  "quietHoursStart": null,
  "quietHoursEnd": null,
  "timeZone": "America/Los_Angeles",
  "capabilities": { "inApp": true, "browser": true, "email": false }
}
```

Quiet hours are optional local times; if start equals end, treat as disabled. Email capability is false unless SMTP is actually configured. Browser delivery is a frontend capability, but the preference persists server-side.

### Email

When SMTP environment settings are present, send due reminder emails to the account email using `spring-boot-starter-mail`; when absent, log/report capability disabled and skip without failing in-app notifications. Test with a mock sender; never require real SMTP in CI/local tests.

### Calendar

`GET /calendar/events?startDate&endDate` returns a unified list:

```json
[{ "id": "workout-10", "type": "WORKOUT", "title": "Upper body", "start": "2026-12-15T18:00:00Z", "end": "2026-12-15T19:00:00Z", "allDay": false, "timeZone": "America/Los_Angeles", "sourceId": 10, "status": "COMPLETED" }]
```

Include workouts, reminders, habits, meals, weight/water entries, and daily routine events where sensible. Bound ranges to 1 year per request; invalid range `400`.

`GET /calendar/export.ics?startDate&endDate` → `200 text/calendar`, valid VEVENTs with UTC or TZID times, escaping, stable UIDs, and correct content disposition. Google Calendar UI/API is exposed only if a real configured integration exists; otherwise the UI offers ICS export.

## 8. Implementation status and verification

This document is the approved baseline. Status must be updated per task in `PHASE2_TASKS.md`; endpoint existence alone is not completion.

Required backend verification per slice:

- DTO validation and malformed input tests.
- Service unit tests for calculations/state transitions/time zones/DST.
- MockMvc authorization tests including a second user's IDs.
- Repository/integration tests on H2/Flyway plus PostgreSQL runtime smoke before final acceptance.
- Additive migrations only; never edit V1–V9 or drop existing data.
- OpenAPI output includes the new routes and security scheme.

Required frontend verification per slice:

- Typed client compiles against documented contracts.
- Unit/integration tests for forms, errors, timers, optimistic rollback, empty/loading/error states.
- Playwright real-backend journey: register → onboard → log real data → reload → verify persistence → analytics reflect data → second-user isolation → logout.
- Responsive and axe checks; no runtime mocks, placeholder buttons, or fake analytics data.

## 9. Contract change protocol

1. Backend updates OpenAPI/code and this document with exact request/response/status changes.
2. Tech lead reviews compatibility and updates `PHASE2_TASKS.md` dependencies.
3. Frontend implements only against the published contract.
4. Integration verifies actual payloads and records any drift immediately.
