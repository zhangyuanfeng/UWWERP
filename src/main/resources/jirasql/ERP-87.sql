ALTER TABLE `notice_debet`
ADD COLUMN `status_id` INT(11) DEFAULT NULL; 

ALTER TABLE `notice_debet_history`
ADD COLUMN `status_id` INT(11) DEFAULT NULL; 

INSERT INTO `erp`.`item_group` (`id`, `group_name`, `group_desc`) VALUES ('75', 'NoticeDebet Status', '借记状态');

INSERT INTO `erp`.`item` (`id`, `group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('371', '75', 'Deleted', '删除的', NULL, NULL, NULL, NULL, NULL);

INSERT INTO `erp`.`item` (`id`, `group_id`, `name`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `sort`) VALUES ('372', '75', 'Created', '创建的', NULL, NULL, NULL, NULL, NULL);
