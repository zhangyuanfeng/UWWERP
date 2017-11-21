-- 添加字段
ALTER TABLE `contract_shipment_event` ADD COLUMN `confirm_lc_bank_id` INT (11) NULL;
ALTER TABLE `contract_shipment_event_history` ADD COLUMN `confirm_lc_bank_id` INT (11) NULL;

-- 时间类型
INSERT INTO item (`group_id`, `name`, `description`) VALUES ('9', 'Confirm LC Bank', 'Confirm LC Bank Event');