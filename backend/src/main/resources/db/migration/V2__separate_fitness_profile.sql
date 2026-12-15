CREATE TABLE fitness_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    date_of_birth DATE,
    gender VARCHAR(32),
    height_cm NUMERIC(6, 2),
    starting_weight_kg NUMERIC(7, 3),
    target_weight_kg NUMERIC(7, 3),
    activity_level VARCHAR(32),
    fitness_goal VARCHAR(32),
    daily_calorie_target INTEGER,
    daily_protein_target_grams NUMERIC(7, 2),
    daily_water_target_ml NUMERIC(8, 2),
    preferred_weight_unit VARCHAR(2) NOT NULL DEFAULT 'KG',
    time_zone VARCHAR(64) NOT NULL DEFAULT 'UTC',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_profile_height_positive CHECK (height_cm IS NULL OR height_cm > 0),
    CONSTRAINT ck_profile_start_weight_positive CHECK (starting_weight_kg IS NULL OR starting_weight_kg > 0),
    CONSTRAINT ck_profile_target_weight_positive CHECK (target_weight_kg IS NULL OR target_weight_kg > 0),
    CONSTRAINT ck_profile_calories_positive CHECK (daily_calorie_target IS NULL OR daily_calorie_target > 0),
    CONSTRAINT ck_profile_protein_positive CHECK (daily_protein_target_grams IS NULL OR daily_protein_target_grams > 0),
    CONSTRAINT ck_profile_water_positive CHECK (daily_water_target_ml IS NULL OR daily_water_target_ml > 0)
);

INSERT INTO fitness_profiles (user_id, date_of_birth, gender, height_cm, starting_weight_kg, time_zone)
SELECT id, date_of_birth, gender, height_cm, weight_kg, COALESCE(time_zone, 'UTC')
FROM users
WHERE date_of_birth IS NOT NULL OR gender IS NOT NULL OR height_cm IS NOT NULL
   OR weight_kg IS NOT NULL OR time_zone IS NOT NULL;

ALTER TABLE users DROP COLUMN date_of_birth;
ALTER TABLE users DROP COLUMN gender;
ALTER TABLE users DROP COLUMN height_cm;
ALTER TABLE users DROP COLUMN weight_kg;
ALTER TABLE users DROP COLUMN time_zone;
