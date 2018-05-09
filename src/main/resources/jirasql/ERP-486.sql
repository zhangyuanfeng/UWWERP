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
