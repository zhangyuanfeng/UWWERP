-- 新增signed date
ALTER TABLE `contract` ADD COLUMN `signed_date`  datetime NULL;
ALTER TABLE `contract_history` ADD COLUMN `signed_date`  datetime NULL;
ALTER TABLE `contract_amend` ADD COLUMN `signed_date`  datetime NULL;

-- 文件操作时间
ALTER TABLE `contract_event_file` ADD COLUMN `action_date`  datetime NULL;

-- 新增文件类型
INSERT INTO `erp`.`item` (`group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('66', 'Loading Docs', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `erp`.`item` (`group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('66', 'Presented Docs', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `erp`.`item` (`group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('66', 'CIQ', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `erp`.`item` (`group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('66', 'Laytime', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `erp`.`item` (`group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('66', 'FrtDiff', NULL, NULL, NULL, NULL, NULL, NULL);
