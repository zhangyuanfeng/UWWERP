/*
Navicat MySQL Data Transfer

Source Server         : localhost
Source Server Version : 50717
Source Host           : localhost:3306
Source Database       : erp

Target Server Type    : MYSQL
Target Server Version : 50717
File Encoding         : 65001

Date: 2017-08-29 15:00:04
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for user_menu_access
-- ----------------------------
DROP TABLE IF EXISTS `user_menu_access`;
CREATE TABLE `user_menu_access` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL,
  `function_id` int(11) DEFAULT NULL,
  `access_flag` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uma_user_fk` (`user_id`),
  KEY `uma_fmd_fk` (`function_id`),
  CONSTRAINT `uma_fmd_fk` FOREIGN KEY (`function_id`) REFERENCES `function_menu_def` (`id`),
  CONSTRAINT `uma_user_fk` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

-- ----------------------------
-- Records of user_menu_access
-- ----------------------------
INSERT INTO `user_menu_access` VALUES ('1', '11', '1', '1');
INSERT INTO `user_menu_access` VALUES ('2', '11', '2', '1');
INSERT INTO `user_menu_access` VALUES ('3', '11', '3', '1');
INSERT INTO `user_menu_access` VALUES ('4', '11', '4', '1');
INSERT INTO `user_menu_access` VALUES ('5', '11', '5', '1');
INSERT INTO `user_menu_access` VALUES ('6', '11', '6', '1');
INSERT INTO `user_menu_access` VALUES ('7', '11', '7', '1');
INSERT INTO `user_menu_access` VALUES ('8', '11', '8', '1');
INSERT INTO `user_menu_access` VALUES ('9', '11', '9', '1');
INSERT INTO `user_menu_access` VALUES ('10', '11', '10', '1');
INSERT INTO `user_menu_access` VALUES ('11', '11', '11', '1');
INSERT INTO `user_menu_access` VALUES ('12', '11', '12', '0');
INSERT INTO `user_menu_access` VALUES ('13', '11', '13', '1');
INSERT INTO `user_menu_access` VALUES ('14', '11', '14', '1');
INSERT INTO `user_menu_access` VALUES ('15', '11', '15', '1');
INSERT INTO `user_menu_access` VALUES ('16', '11', '16', '1');
INSERT INTO `user_menu_access` VALUES ('17', '11', '17', '1');
INSERT INTO `user_menu_access` VALUES ('18', '11', '18', '1');
INSERT INTO `user_menu_access` VALUES ('19', '11', '19', '1');
INSERT INTO `user_menu_access` VALUES ('20', '11', '20', '1');
