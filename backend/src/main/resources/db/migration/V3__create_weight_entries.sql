CREATE TABLE weight_entries (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    entry_date DATE NOT NULL,
    weight_kg NUMERIC(7, 3) NOT NULL CHECK (weight_kg > 0),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_weight_user_date UNIQUE (user_id, entry_date)
);

CREATE INDEX ix_weight_user_date ON weight_entries (user_id, entry_date DESC);
