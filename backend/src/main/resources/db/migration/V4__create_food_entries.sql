CREATE TABLE food_entries (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    food_name VARCHAR(120) NOT NULL,
    quantity NUMERIC(9, 3) NOT NULL CHECK (quantity > 0),
    quantity_unit VARCHAR(32) NOT NULL,
    calories NUMERIC(9, 2) NOT NULL CHECK (calories >= 0),
    protein_grams NUMERIC(8, 2) CHECK (protein_grams IS NULL OR protein_grams >= 0),
    carbohydrates_grams NUMERIC(8, 2) CHECK (carbohydrates_grams IS NULL OR carbohydrates_grams >= 0),
    fat_grams NUMERIC(8, 2) CHECK (fat_grams IS NULL OR fat_grams >= 0),
    meal_type VARCHAR(16) NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_food_user_consumed_at ON food_entries(user_id, consumed_at);
