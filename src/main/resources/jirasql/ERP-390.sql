-- 新增字段，及修复数据
ALTER TABLE `trust_receipt` ADD COLUMN `settle_date` datetime DEFAULT NULL;

ALTER TABLE `trust_receipt_history` ADD COLUMN `settle_date` datetime DEFAULT NULL;
ALTER TABLE `trust_receipt_history` ADD COLUMN `settled_amt` DOUBLE DEFAULT NULL;
ALTER TABLE `trust_receipt_history` ADD COLUMN `contract_payment_id` INT(11) DEFAULT NULL;

UPDATE trust_receipt SET settle_date = DATE(update_time) WHERE settled_amt IS NOT NULL;
UPDATE trust_receipt_history SET settle_date = DATE(update_time) WHERE settled_amt IS NOT NULL;