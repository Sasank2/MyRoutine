CREATE TABLE user_foods (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    brand VARCHAR(120),
    serving_label VARCHAR(80) NOT NULL,
    serving_grams NUMERIC(9,3),
    calories NUMERIC(9,2) NOT NULL,
    protein_grams NUMERIC(8,2),
    carbohydrates_grams NUMERIC(8,2),
    fat_grams NUMERIC(8,2),
    fiber_grams NUMERIC(8,2),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_user_foods_owner ON user_foods(user_id,name);
CREATE TABLE food_favorites (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider_food_id VARCHAR(120) NOT NULL,
    food_name VARCHAR(120) NOT NULL,
    food_source VARCHAR(24) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id,provider_food_id)
);
CREATE INDEX ix_food_favorites_owner ON food_favorites(user_id,created_at DESC);
