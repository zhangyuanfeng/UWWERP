ALTER TABLE bl_pool ADD COLUMN operator_user_id INT;
ALTER TABLE bl_pool_history ADD COLUMN create_date datetime;
ALTER TABLE bl_pool_history ADD COLUMN operator_user_id INT;