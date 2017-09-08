/* 新增数据 */
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend', 0, 'Long Term Amend');
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend Posted', 0, 'Long Term Amend Posted');
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend Rejected', 0, 'Long Term Amend Rejected');

UPDATE `contract_status` SET `status_name`='Long Term Posted' WHERE `status_name`='Long Term Pending Approval';

/* 新增表 */
CREATE TABLE `long_term_contract_amend` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `long_term_contract_amend_id` int(11) NOT NULL,
  `lt_contract_ref` varchar(50) DEFAULT NULL,
  `int_bu` int(11) DEFAULT NULL,
  `counterparty` int(11) DEFAULT NULL,
  `status_id` int(11) DEFAULT NULL,
  `trader_id` int(11) DEFAULT NULL,
  `operator_id` int(11) DEFAULT NULL,
  `broker_id` int(11) DEFAULT NULL,
  `contract_create_date` datetime DEFAULT NULL,
  `contract_date` datetime DEFAULT NULL,
  `contract_expired_date` datetime DEFAULT NULL,
  `quantity` double DEFAULT NULL,
  `quantity_unit` int(11) DEFAULT NULL,
  `regard_as_id` int(11) DEFAULT NULL,
  `counterparty_ref` varchar(100) DEFAULT NULL,
  `additional_remarks` varchar(255) DEFAULT NULL,
  `version` int(10) DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `FK_LTCA_1` FOREIGN KEY (`long_term_contract_amend_id`) REFERENCES `long_term_contract` (`id`),
  CONSTRAINT `FK_LTCA_2` FOREIGN KEY (`int_bu`) REFERENCES `company_team` (`id`),
  CONSTRAINT `FK_LTCA_3` FOREIGN KEY (`counterparty`) REFERENCES `company` (`id`),
  CONSTRAINT `FK_LTCA_4` FOREIGN KEY (`status_id`) REFERENCES `contract_status` (`id`),
  CONSTRAINT `FK_LTCA_5` FOREIGN KEY (`trader_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FK_LTCA_6` FOREIGN KEY (`operator_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FK_LTCA_7` FOREIGN KEY (`broker_id`) REFERENCES `company` (`id`),
  CONSTRAINT `FK_LTCA_8` FOREIGN KEY (`quantity_unit`) REFERENCES `item` (`id`),
  CONSTRAINT `FK_LTCA_9` FOREIGN KEY (`regard_as_id`) REFERENCES `company` (`id`)
);