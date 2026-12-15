# Phase 1 database relationships

```mermaid
erDiagram
    USERS ||--o| FITNESS_PROFILES : has
    USERS ||--o{ WEIGHT_ENTRIES : records
    USERS ||--o{ FOOD_ENTRIES : logs
    USERS ||--o{ WATER_ENTRIES : logs
    USERS ||--o{ WORKOUT_SESSIONS : performs
    WORKOUT_SESSIONS ||--o{ WORKOUT_MUSCLE_GROUPS : targets
    WORKOUT_SESSIONS ||--o{ WORKOUT_EXERCISES : contains
    WORKOUT_EXERCISES ||--o{ EXERCISE_SETS : has
    USERS ||--o{ HABITS : creates
    HABITS ||--o{ HABIT_SCHEDULE_DAYS : scheduled_for
    HABITS ||--o{ HABIT_COMPLETIONS : completes
    USERS ||--o{ DAILY_ACTIVITIES : records
    DAILY_ACTIVITIES ||--o{ PRODUCTIVITY_SESSIONS : contains
    USERS ||--o{ REMINDERS : schedules
    REMINDERS ||--o{ REMINDER_WEEKDAYS : repeats_on

    USERS {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar password_hash
        timestamptz created_at
        timestamptz updated_at
    }
    FITNESS_PROFILES {
        bigint id PK
        bigint user_id FK_UK
        date date_of_birth
        varchar gender
        numeric height_cm
        numeric starting_weight_kg
        numeric target_weight_kg
        varchar activity_level
        varchar fitness_goal
        integer daily_calorie_target
        numeric daily_protein_target_grams
        numeric daily_water_target_ml
        varchar preferred_weight_unit
        varchar time_zone
    }
    WEIGHT_ENTRIES {
        bigint id PK
        bigint user_id FK
        date entry_date
        numeric weight_kg
    }
    FOOD_ENTRIES {
        bigint id PK
        bigint user_id FK
        varchar food_name
        numeric quantity
        varchar quantity_unit
        numeric calories
        numeric protein_grams
        numeric carbohydrates_grams
        numeric fat_grams
        varchar meal_type
        timestamptz consumed_at
    }
    WATER_ENTRIES {
        bigint id PK
        bigint user_id FK
        numeric amount_ml
        timestamptz consumed_at
    }
    WORKOUT_SESSIONS {
        bigint id PK
        bigint user_id FK
        date workout_date
        timestamptz started_at
        timestamptz ended_at
    }
    WORKOUT_MUSCLE_GROUPS {
        bigint workout_id PK_FK
        varchar muscle_group PK
    }
    WORKOUT_EXERCISES {
        bigint id PK
        bigint workout_id FK
        varchar exercise_name
        integer exercise_order
        integer cardio_duration_seconds
        numeric cardio_distance_meters
    }
    EXERCISE_SETS {
        bigint id PK
        bigint exercise_id FK
        integer set_order
        integer repetitions
        numeric weight_kg
        integer rest_duration_seconds
    }
    HABITS {
        bigint id PK
        bigint user_id FK
        varchar name
        boolean daily_schedule
        boolean active
    }
    HABIT_SCHEDULE_DAYS {
        bigint habit_id PK_FK
        varchar day_of_week PK
    }
    HABIT_COMPLETIONS {
        bigint id PK
        bigint habit_id FK
        date completion_date UK
        timestamptz completed_at
    }
    DAILY_ACTIVITIES {
        bigint id PK
        bigint user_id FK
        date activity_date UK
        time wake_up_time
        time bedtime
        varchar notes
    }
    PRODUCTIVITY_SESSIONS {
        bigint id PK
        bigint daily_activity_id FK
        timestamptz started_at
        timestamptz ended_at
    }
    REMINDERS {
        bigint id PK
        bigint user_id FK
        varchar type
        varchar recurrence
        time local_time
        varchar time_zone
        timestamptz next_fire_at
        boolean enabled
    }
    REMINDER_WEEKDAYS {
        bigint reminder_id PK_FK
        varchar day_of_week PK
    }
```
