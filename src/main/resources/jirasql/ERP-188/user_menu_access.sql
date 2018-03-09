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

INSERT INTO `user_menu_access` (user_id,function_id,access_flag)
select ur.id, fu.id , 1 from user as ur
LEFT JOIN function_menu_def fu on 1=1;