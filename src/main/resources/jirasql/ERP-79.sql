ALTER TABLE `ladingbill`
ADD COLUMN `issued_place` VARCHAR(255) DEFAULT NULL AFTER `issue_date`; 

ALTER TABLE `ladingbill_history`
ADD COLUMN `issued_place` VARCHAR(255) DEFAULT NULL AFTER `issue_date`;