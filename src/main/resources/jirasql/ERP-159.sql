/* 创建合同变更记录 */
CREATE TABLE `contract_confirmed_transfer` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `contract_id` INT(11) NOT NULL,
  `event_id` INT(11) NOT NULL,
  `trader_id` INT(11) NOT NULL,
  `profit_center_id` INT(11) NOT NULL,
  `transfer_description` VARCHAR(255) DEFAULT NULL,
  `latest_trader_id` INT(11) NOT NULL,
  `latest_profit_center_id` INT(11) NOT NULL,
   `create_by` INT(11) DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `FK_transfer_contract_id` FOREIGN KEY (`contract_id`) REFERENCES `contract` (`id`),
  CONSTRAINT `FK_transfer_event_id` FOREIGN KEY (`event_id`) REFERENCES `contract_shipment_event` (`id`),
  CONSTRAINT `FK_transfer_trader` FOREIGN KEY (`trader_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FK_transfer_profit_center` FOREIGN KEY (`profit_center_id`) REFERENCES `company_team` (`id`),
  CONSTRAINT `FK_transfer_trader_latest` FOREIGN KEY (`latest_trader_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FK_transfer_profit_center_latest` FOREIGN KEY (`latest_profit_center_id`) REFERENCES `company_team` (`id`),
  CONSTRAINT `FK_transfer_create_by` FOREIGN KEY (`create_by`) REFERENCES `user` (`id`)
);

/* 增加内部转让事件字段 */
INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Internal Transfer' `name`, 'Contract Trader Change' description
FROM `item_group` g
WHERE g.`group_name` = 'Contract Event';