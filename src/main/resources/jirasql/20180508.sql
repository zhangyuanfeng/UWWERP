-- ERP-486
-- ----------------------------
-- Table structure for commodity_group
-- ----------------------------
DROP TABLE IF EXISTS `commodity_group`;
CREATE TABLE `commodity_group` (
  `id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of commodity_group
-- ----------------------------
INSERT INTO `commodity_group` VALUES ('1', 'IRON ORE', '铁矿');
INSERT INTO `commodity_group` VALUES ('2', 'Coal', '煤炭');
INSERT INTO `commodity_group` VALUES ('3', 'CHROME ORE', '合金');
INSERT INTO `commodity_group` VALUES ('4', 'Nickel', '镍矿');


-- ----------------------------
-- Table structure for commodity_group_item_mapping
-- ----------------------------
DROP TABLE IF EXISTS `commodity_group_item_mapping`;
CREATE TABLE `commodity_group_item_mapping` (
  `id` int(11) NOT NULL,
  `commodity_group_id` int(11) DEFAULT NULL,
  `item_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of commodity_group_item_mapping
-- ----------------------------
INSERT INTO `commodity_group_item_mapping` VALUES ('1', '1', '23');
INSERT INTO `commodity_group_item_mapping` VALUES ('2', '1', '24');
INSERT INTO `commodity_group_item_mapping` VALUES ('3', '1', '25');
INSERT INTO `commodity_group_item_mapping` VALUES ('4', '1', '328');
INSERT INTO `commodity_group_item_mapping` VALUES ('5', '2', '72');
INSERT INTO `commodity_group_item_mapping` VALUES ('6', '3', '507');
INSERT INTO `commodity_group_item_mapping` VALUES ('7', '4', '73');

-- ----------------------------
-- Table structure for commodity_group_team_mapping
-- ----------------------------
DROP TABLE IF EXISTS `commodity_group_team_mapping`;
CREATE TABLE `commodity_group_team_mapping` (
  `id` int(11) NOT NULL,
  `commodity_group_id` int(11) DEFAULT NULL,
  `company_team_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of commodity_group_team_mapping
-- ----------------------------
INSERT INTO `commodity_group_team_mapping` VALUES ('1', '1', '14');
INSERT INTO `commodity_group_team_mapping` VALUES ('2', '1', '30');
INSERT INTO `commodity_group_team_mapping` VALUES ('3', '1', '19');
INSERT INTO `commodity_group_team_mapping` VALUES ('4', '1', '16');
INSERT INTO `commodity_group_team_mapping` VALUES ('5', '1', '26');
INSERT INTO `commodity_group_team_mapping` VALUES ('6', '1', '29');
INSERT INTO `commodity_group_team_mapping` VALUES ('7', '2', '15');
INSERT INTO `commodity_group_team_mapping` VALUES ('8', '3', '32');
INSERT INTO `commodity_group_team_mapping` VALUES ('9', '4', '27');


-- 调整部门
ALTER TABLE `company_department` ADD COLUMN `is_special`  bit(1) NULL;
update company_department SET is_special = TRUE where id in (2,3,8);
update company_department SET is_special = FALSE where id not in (2,3,8);


-- ERP-492
-- 新增权限
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('36', 'returnBLView', '2', '1');

-- 新增字段
ALTER TABLE contract_shipment_event ADD COLUMN bdm_id int(11) DEFAULT NULL;

ALTER TABLE disport_declaration ADD COLUMN memo VARCHAR(255) DEFAULT NULL;

-- ERP-493
INSERT INTO item(`group_id`, `name`, `description`) VALUES (34, 'Freight Price', '运费');

INSERT INTO price_component_detail(`component_detail`, `component_name`, `component_type`, `precision_value`, `uom_id`, `main_component`) 
SELECT '', 'Freight', t.id, NULL, NULL, NULL
FROM `item` t
WHERE t.`name` = 'Freight Price';

-- ERP-488
INSERT INTO function_menu_def(menu_view_name,`level`,basic_function) VALUES('onSignContract', 2, 1);

-- ERP-491
-- fix the same ship name
UPDATE contract_shipment_event SET vessel_id = 327 WHERE vessel_id = 328;
UPDATE contract_shipment_event SET vessel_id = 122 WHERE vessel_id = 123;

UPDATE pre_insurance SET vessel_id = 327 WHERE vessel_id = 328;
UPDATE pre_insurance SET vessel_id = 122 WHERE vessel_id = 123;

DELETE FROM ship where id = 328;
DELETE FROM ship where id = 123;

-- new function
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('33', 'resourceNotFinalInvoiceView', '2', '1');

-- ERP-490
INSERT INTO function_menu_def(menu_view_name,`level`,basic_function) VALUES('parameterView', 2, 1);

-- ERP-489
INSERT INTO function_menu_def(menu_view_name,`level`,basic_function) VALUES('needingLCContractView', 2, 1);

-- ERP-487
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('31', 'contractSummaryView', '2', '1');
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('32', 'offerSummaryView', '2', '1');

-- ERP-482
-- ----------------------------
-- Table structure for notice_type
-- ----------------------------
DROP TABLE IF EXISTS `notice_type`;
CREATE TABLE `notice_type` (
  `id` int(11) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of notice_type
-- ----------------------------
INSERT INTO `notice_type` VALUES ('1', 'Complete Invoice');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT,
  `target_user_id` int(11) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `notice_type_id` int(11) DEFAULT NULL,
  `notice_data_id` int(11) DEFAULT NULL,
  `notice_data_ref` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=475 DEFAULT CHARSET=utf8;

-- ERP-498
ALTER TABLE `contract_invoice` ADD COLUMN `payment_due_date` DATE NULL;

-- ERP-500
ALTER TABLE contract ADD COLUMN signer VARCHAR(255) NULL;
ALTER TABLE contract_amend ADD COLUMN signer VARCHAR(255) NULL;
ALTER TABLE contract_history ADD COLUMN signer VARCHAR(255) NULL;

-- 503
-- 新增确实的Actual Results事件
INSERT INTO contract_shipment_event(contract_id, event_id, event_name, event_time, contractresource_id, create_by)
SELECT
	dde.contract_id, 136, 'Actual Results', dde.event_time, dde.contractresource_id, dde.create_by
FROM contract_shipment_event dde
LEFT JOIN contract_shipment_event are ON are.contractresource_id = dde.contractresource_id AND are.event_id = 136
WHERE dde.event_id = 20 AND are.id IS NULL
GROUP BY dde.contractresource_id;

-- 新增确实的Loading Quality事件
INSERT INTO contract_shipment_event(contract_id, event_id, event_name, event_time, contractresource_id, create_by)
SELECT
	dde.contract_id, 132, 'Loading Quality', dde.event_time, dde.contractresource_id, dde.create_by
FROM contract_shipment_event dde
LEFT JOIN contract_shipment_event are ON are.contractresource_id = dde.contractresource_id AND are.event_id = 132
WHERE dde.event_id = 18  AND are.id IS NULL
GROUP BY dde.id;

-- 修复cost payment term
UPDATE contract_cost SET payment_term = 11 where payment_term = 167;