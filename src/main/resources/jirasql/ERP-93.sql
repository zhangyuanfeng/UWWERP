INSERT INTO `erp`.`item_group` (`id`, `group_name`, `group_desc`) VALUES ('78', 'Attachment Status', '附件状态');
INSERT INTO `erp`.`item` (`id`, `group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('383', '78', 'Valid', '有效的', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `erp`.`item` (`id`, `group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('384', '78', 'InValid', '无效的', NULL, NULL, NULL, NULL, NULL);

ALTER TABLE `contract_event_file` ADD COLUMN `status_id`  int(11) NULL;
ALTER TABLE `contract_event_file_history` ADD COLUMN `status_id`  int(11) NULL;
ALTER TABLE `contract_event_file_history` ADD COLUMN `attachment_type`  int(11) NULL;

UPDATE contract_event_file SET status_id = 383;
