/* 创建detail,detail_history表 */
CREATE TABLE `loi_detail` (
	`id` INT(11) NOT NULL AUTO_INCREMENT,
	`loi_id` INT(11) DEFAULT NULL,
	`resource_id` INT(11) DEFAULT NULL,
	`disport_id` INT(11) DEFAULT NULL,
	`counterparty_id` INT(11) DEFAULT NULL,
	`loi_deliver_to` INT(11) DEFAULT NULL,
	`loi_issued_by` INT(11) DEFAULT NULL,
	
	PRIMARY KEY (`id`),

	KEY `FK_LOI_DETAIL_1` (`loi_id`),
	KEY `FK_LOI_DETAIL_2` (`resource_id`),
	KEY `FK_LOI_DETAIL_3` (`disport_id`),
	KEY `FK_LOI_DETAIL_4` (`counterparty_id`),
	KEY `FK_LOI_DETAIL_5` (`loi_deliver_to`),
    KEY `FK_LOI_DETAIL_6` (`loi_issued_by`),

	CONSTRAINT `FK_LOI_DETAIL_1` FOREIGN KEY (`loi_id`) REFERENCES `loi` (`id`),
	CONSTRAINT `FK_LOI_DETAIL_2` FOREIGN KEY (`resource_id`) REFERENCES `contractresource` (`id`),
	CONSTRAINT `FK_LOI_DETAIL_3` FOREIGN KEY (`disport_id`) REFERENCES `port` (`id`),
    CONSTRAINT `FK_LOI_DETAIL_4` FOREIGN KEY (`counterparty_id`) REFERENCES `company` (`id`),
	CONSTRAINT `FK_LOI_DETAIL_5` FOREIGN KEY (`loi_deliver_to`) REFERENCES `company` (`id`),
	CONSTRAINT `FK_LOI_DETAIL_6` FOREIGN KEY (`loi_issued_by`) REFERENCES `company` (`id`)
) 

CREATE TABLE `loi_detail_history` (
	`id` INT(11) NOT NULL AUTO_INCREMENT,
	`loi_id` INT(11) DEFAULT NULL,
	`resource_id` INT(11) DEFAULT NULL,
	`disport_id` INT(11) DEFAULT NULL,
	`counterparty_id` INT(11) DEFAULT NULL,
	`loi_deliver_to` INT(11) DEFAULT NULL,
	`loi_issued_by` INT(11) DEFAULT NULL,
	`loi_detail_id` INT(11) DEFAULT NULL,
	`version` INT(11) DEFAULT NULL,
	`update_user_id` INT(11) DEFAULT NULL,
	`update_date` DATETIME DEFAULT NULL,
	`operation_type` INT(11) DEFAULT NULL,
	
	PRIMARY KEY (`id`)
)

/* 主表resource, disport，CounterParty , loi_deliver_to ， loi_issued_by复制到detail表中 */
/* 执行一次 */
INSERT INTO `loi_detail`(`loi_id`, `resource_id`, `disport_id`, `loi_deliver_to`, `loi_issued_by`)
SELECT l.`id`, l.`resource_id`, l.`disport` AS `disport_id`, l.`loi_deliver_to`, l.`loi_issued_by`
FROM `loi` AS l

/* 删除字段 */
/*
ALTER TABLE `loi` DROP COLUMN resource_id;
ALTER TABLE `loi` DROP COLUMN disport;
ALTER TABLE `loi` DROP COLUMN loi_deliver_to;
ALTER TABLE `loi` DROP COLUMN loi_issued_by;

ALTER TABLE `loi_history` DROP COLUMN loi_deliver_to;
*/