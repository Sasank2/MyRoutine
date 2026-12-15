CREATE TABLE reminders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL,
    message VARCHAR(1000),
    type VARCHAR(24) NOT NULL,
    recurrence VARCHAR(12) NOT NULL,
    local_time TIME NOT NULL,
    one_time_date DATE,
    time_zone VARCHAR(64) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    next_fire_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_reminder_once_date CHECK (recurrence <> 'ONCE' OR one_time_date IS NOT NULL)
);
CREATE INDEX ix_reminders_due ON reminders(enabled, next_fire_at);
CREATE INDEX ix_reminders_user ON reminders(user_id);

CREATE TABLE reminder_weekdays (
    reminder_id BIGINT NOT NULL REFERENCES reminders(id) ON DELETE CASCADE,
    day_of_week VARCHAR(10) NOT NULL,
    PRIMARY KEY (reminder_id, day_of_week)
);
