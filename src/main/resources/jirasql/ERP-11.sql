ALTER TABLE `bl_transfer`
ADD COLUMN `notes` VARCHAR(255) DEFAULT NULL; 

ALTER TABLE `bl_transfer_history`
ADD COLUMN `notes` VARCHAR(255) DEFAULT NULL AFTER `create_time`;