ALTER TABLE food_entries ADD COLUMN fiber_grams NUMERIC(8, 2);
ALTER TABLE food_entries ADD COLUMN provider_food_id VARCHAR(120);
ALTER TABLE food_entries ADD COLUMN food_source VARCHAR(24);

CREATE TABLE app_notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(32) NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP WITH TIME ZONE,
    source_type VARCHAR(32),
    source_id BIGINT,
    dedupe_key VARCHAR(180) NOT NULL UNIQUE
);
CREATE INDEX idx_notifications_user_created ON app_notifications(user_id, created_at DESC);

CREATE TABLE notification_preferences (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    browser_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    workout_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    meal_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    water_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    weight_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    habit_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    quiet_hours_start TIME,
    quiet_hours_end TIME
);
