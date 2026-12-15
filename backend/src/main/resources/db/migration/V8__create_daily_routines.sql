CREATE TABLE daily_activities (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    activity_date DATE NOT NULL,
    wake_up_time TIME,
    bedtime TIME,
    notes VARCHAR(4000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_daily_activity_user_date UNIQUE (user_id, activity_date)
);
CREATE INDEX ix_daily_activity_user_date ON daily_activities(user_id, activity_date DESC);

CREATE TABLE productivity_sessions (
    id BIGSERIAL PRIMARY KEY,
    daily_activity_id BIGINT NOT NULL REFERENCES daily_activities(id) ON DELETE CASCADE,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ended_at TIMESTAMP WITH TIME ZONE NOT NULL,
    description VARCHAR(300),
    CONSTRAINT ck_productivity_session_time CHECK (ended_at > started_at)
);
CREATE INDEX ix_productivity_daily_activity ON productivity_sessions(daily_activity_id, started_at);
