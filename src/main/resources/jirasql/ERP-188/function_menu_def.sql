/*
Navicat MySQL Data Transfer

Source Server         : localhost
Source Server Version : 50717
Source Host           : localhost:3306
Source Database       : erp

Target Server Type    : MYSQL
Target Server Version : 50717
File Encoding         : 65001

Date: 2017-08-29 14:58:54
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for function_menu_def
-- ----------------------------
DROP TABLE IF EXISTS `function_menu_def`;
CREATE TABLE `function_menu_def` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `menu_view_name` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

-- ----------------------------
-- Records of function_menu_def
-- ----------------------------
INSERT INTO `function_menu_def` VALUES ('1', 'homeView', '1');
INSERT INTO `function_menu_def` VALUES ('2', 'physicalView', '1');
INSERT INTO `function_menu_def` VALUES ('3', 'derivativeView', '1');
INSERT INTO `function_menu_def` VALUES ('4', 'excelView', '1');
INSERT INTO `function_menu_def` VALUES ('5', 'companyTypeView', '1');
INSERT INTO `function_menu_def` VALUES ('6', 'financeView', '1');
INSERT INTO `function_menu_def` VALUES ('7', 'userMemberView', '1');
INSERT INTO `function_menu_def` VALUES ('8', 'manageView', '1');
INSERT INTO `function_menu_def` VALUES ('9', 'reportView', '1');
INSERT INTO `function_menu_def` VALUES ('10', 'longTermContractView', '2');
INSERT INTO `function_menu_def` VALUES ('11', 'IntentionView', '2');
INSERT INTO `function_menu_def` VALUES ('12', 'contractView', '2');
INSERT INTO `function_menu_def` VALUES ('13', 'ContractCostView', '2');
INSERT INTO `function_menu_def` VALUES ('14', 'LCView', '2');
INSERT INTO `function_menu_def` VALUES ('15', 'InvoiceView', '2');
INSERT INTO `function_menu_def` VALUES ('16', 'PaymentView', '2');
INSERT INTO `function_menu_def` VALUES ('17', 'confirmPaymentView', '2');
INSERT INTO `function_menu_def` VALUES ('18', 'noticeDebet', '2');
INSERT INTO `function_menu_def` VALUES ('19', 'insuranceMainView', '2');
INSERT INTO `function_menu_def` VALUES ('20', 'noticePaymentArrivalView', '2');
