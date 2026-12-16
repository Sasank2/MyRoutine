ALTER TABLE workout_sessions ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'COMPLETED';
ALTER TABLE workout_sessions ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
CREATE INDEX ix_workout_active_user ON workout_sessions(user_id, status);
