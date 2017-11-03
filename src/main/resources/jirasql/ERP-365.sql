ALTER TABLE contractresource ADD COLUMN `is_request_lc` bit DEFAULT 0 NULL;
ALTER TABLE contractresource_history ADD COLUMN `is_request_lc` bit DEFAULT 0 NULL;