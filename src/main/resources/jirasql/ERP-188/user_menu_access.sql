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

-- lizijun
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 1, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 2, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 3, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 4, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 5, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 6, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 7, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 8, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 9, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 10, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 11, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 12, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 13, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 14, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 15, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 16, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 17, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 18, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 19, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (11, 20, 1);

--xiaoyu
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 1, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 2, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 3, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 4, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 5, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 6, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 7, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 8, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 9, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 10, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 11, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 12, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 13, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 14, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 15, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 16, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 17, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 18, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 19, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (40, 20, 1);

-- yuelei
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 1, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 2, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 3, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 4, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 5, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 6, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 7, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 8, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 9, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 10, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 11, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 12, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 13, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 14, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 15, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 16, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 17, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 18, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 19, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (57, 20, 1);

-- xieminling
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 1, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 2, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 3, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 4, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 5, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 6, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 7, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 8, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 9, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 10, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 11, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 12, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 13, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 14, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 15, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 16, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 17, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 18, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 19, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (35, 20, 1);

-- zhangcheng
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 1, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 2, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 3, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 4, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 5, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 6, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 7, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 8, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 9, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 10, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 11, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 12, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 13, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 14, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 15, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 16, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 17, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 18, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 19, 1);
INSERT INTO `user_menu_access` (user_id,function_id,access_flag) VALUES (58, 20, 1);