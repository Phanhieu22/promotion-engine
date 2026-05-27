UPDATE promotions
SET is_active = false
WHERE type IN ('VIP', 'BUY_X_GET_Y');
