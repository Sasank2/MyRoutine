CREATE TABLE meal_presets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    kind VARCHAR(16) NOT NULL,
    name VARCHAR(120) NOT NULL,
    servings INTEGER NOT NULL,
    calories_per_serving NUMERIC(9,2) NOT NULL,
    protein_per_serving NUMERIC(8,2),
    carbs_per_serving NUMERIC(8,2),
    fat_per_serving NUMERIC(8,2),
    fiber_per_serving NUMERIC(8,2),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_meal_presets_owner_kind ON meal_presets(user_id,kind,name);
CREATE TABLE meal_preset_ingredients (
    id BIGSERIAL PRIMARY KEY,
    preset_id BIGINT NOT NULL REFERENCES meal_presets(id) ON DELETE CASCADE,
    food_name VARCHAR(120) NOT NULL,
    quantity NUMERIC(9,3) NOT NULL,
    quantity_unit VARCHAR(32) NOT NULL,
    calories NUMERIC(9,2) NOT NULL,
    protein_grams NUMERIC(8,2),
    carbohydrates_grams NUMERIC(8,2),
    fat_grams NUMERIC(8,2),
    fiber_grams NUMERIC(8,2),
    display_order INTEGER NOT NULL
);
