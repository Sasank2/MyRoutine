CREATE TABLE workout_sessions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    workout_date DATE NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE,
    ended_at TIMESTAMP WITH TIME ZONE,
    notes VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_workout_time_range CHECK (ended_at IS NULL OR started_at IS NULL OR ended_at > started_at)
);
CREATE INDEX ix_workout_user_date ON workout_sessions(user_id, workout_date DESC);

CREATE TABLE workout_muscle_groups (
    workout_id BIGINT NOT NULL REFERENCES workout_sessions(id) ON DELETE CASCADE,
    muscle_group VARCHAR(24) NOT NULL,
    PRIMARY KEY (workout_id, muscle_group)
);

CREATE TABLE workout_exercises (
    id BIGSERIAL PRIMARY KEY,
    workout_id BIGINT NOT NULL REFERENCES workout_sessions(id) ON DELETE CASCADE,
    exercise_order INTEGER NOT NULL,
    exercise_name VARCHAR(120) NOT NULL,
    notes VARCHAR(2000),
    cardio_duration_seconds INTEGER,
    cardio_distance_meters NUMERIC(9, 2),
    CONSTRAINT ck_cardio_duration_positive CHECK (cardio_duration_seconds IS NULL OR cardio_duration_seconds > 0),
    CONSTRAINT ck_cardio_distance_positive CHECK (cardio_distance_meters IS NULL OR cardio_distance_meters > 0)
);

CREATE TABLE exercise_sets (
    id BIGSERIAL PRIMARY KEY,
    exercise_id BIGINT NOT NULL REFERENCES workout_exercises(id) ON DELETE CASCADE,
    set_order INTEGER NOT NULL,
    repetitions INTEGER,
    weight_kg NUMERIC(8, 3),
    rest_duration_seconds INTEGER,
    CONSTRAINT ck_set_reps_positive CHECK (repetitions IS NULL OR repetitions > 0),
    CONSTRAINT ck_set_weight_nonnegative CHECK (weight_kg IS NULL OR weight_kg >= 0),
    CONSTRAINT ck_set_rest_nonnegative CHECK (rest_duration_seconds IS NULL OR rest_duration_seconds >= 0)
);
CREATE INDEX ix_exercise_name ON workout_exercises(exercise_name);
