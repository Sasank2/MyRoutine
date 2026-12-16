CREATE TABLE exercise_catalog (
    id BIGSERIAL PRIMARY KEY,
    owner_user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    muscle_group VARCHAR(24) NOT NULL,
    equipment VARCHAR(40),
    cardio BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_exercise_catalog_owner ON exercise_catalog(owner_user_id, active, muscle_group);
CREATE TABLE workout_templates (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, name)
);
CREATE TABLE workout_template_muscles (
    template_id BIGINT NOT NULL REFERENCES workout_templates(id) ON DELETE CASCADE,
    muscle_group VARCHAR(24) NOT NULL,
    PRIMARY KEY(template_id, muscle_group)
);
CREATE TABLE workout_template_exercises (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES workout_templates(id) ON DELETE CASCADE,
    exercise_catalog_id BIGINT REFERENCES exercise_catalog(id) ON DELETE SET NULL,
    exercise_name VARCHAR(120) NOT NULL,
    target_sets INTEGER NOT NULL DEFAULT 3,
    target_reps INTEGER NOT NULL DEFAULT 10,
    target_weight_kg NUMERIC(8,3),
    rest_seconds INTEGER NOT NULL DEFAULT 90,
    notes VARCHAR(1000),
    display_order INTEGER NOT NULL
);
ALTER TABLE workout_exercises ADD COLUMN exercise_catalog_id BIGINT REFERENCES exercise_catalog(id) ON DELETE SET NULL;

INSERT INTO exercise_catalog(owner_user_id,name,muscle_group,equipment,cardio) VALUES
(NULL,'Barbell Bench Press','CHEST','BARBELL',FALSE),(NULL,'Push-Up','CHEST','BODYWEIGHT',FALSE),(NULL,'Dumbbell Fly','CHEST','DUMBBELL',FALSE),
(NULL,'Barbell Row','BACK','BARBELL',FALSE),(NULL,'Lat Pulldown','BACK','CABLE',FALSE),(NULL,'Pull-Up','BACK','BODYWEIGHT',FALSE),
(NULL,'Dumbbell Curl','BICEPS','DUMBBELL',FALSE),(NULL,'Hammer Curl','BICEPS','DUMBBELL',FALSE),(NULL,'Cable Curl','BICEPS','CABLE',FALSE),
(NULL,'Triceps Pushdown','TRICEPS','CABLE',FALSE),(NULL,'Overhead Extension','TRICEPS','DUMBBELL',FALSE),(NULL,'Close-Grip Press','TRICEPS','BARBELL',FALSE),
(NULL,'Overhead Press','SHOULDERS','BARBELL',FALSE),(NULL,'Lateral Raise','SHOULDERS','DUMBBELL',FALSE),(NULL,'Face Pull','SHOULDERS','CABLE',FALSE),
(NULL,'Back Squat','LEGS','BARBELL',FALSE),(NULL,'Romanian Deadlift','LEGS','BARBELL',FALSE),(NULL,'Leg Press','LEGS','MACHINE',FALSE),
(NULL,'Plank','ABS','BODYWEIGHT',FALSE),(NULL,'Cable Crunch','ABS','CABLE',FALSE),(NULL,'Dead Bug','ABS','BODYWEIGHT',FALSE),
(NULL,'Goblet Squat','LOWER_BODY','DUMBBELL',FALSE),(NULL,'Dumbbell Bench Press','UPPER_BODY','DUMBBELL',FALSE),(NULL,'Deadlift','FULL_BODY','BARBELL',FALSE),
(NULL,'Treadmill Run','CARDIO','TREADMILL',TRUE),(NULL,'Cycling','CARDIO','BIKE',TRUE),(NULL,'Rowing Machine','CARDIO','ROWER',TRUE);
