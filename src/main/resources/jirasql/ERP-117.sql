/* 创建history */
CREATE TABLE `derivative_balance_history` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `tradedate` DATE DEFAULT NULL,
  `account_id` INT(11) DEFAULT NULL,
  `balance_amount` DOUBLE(18,2) DEFAULT NULL,
  `realized_amount` DOUBLE(18,2) DEFAULT NULL,
  `unrealized_amount` DOUBLE(18,2) DEFAULT NULL,
  `deposit_amount` DOUBLE(18,2) DEFAULT NULL,
  `trade_cost` DOUBLE(18,2) DEFAULT NULL,
  `derivative_balance_id` INT(11) DEFAULT NULL,
  `version` INT(11) DEFAULT NULL,
  `update_user_id` INT(11) DEFAULT NULL,
  `update_date` DATETIME DEFAULT NULL,
  `operation_type` INT(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);
/* 修改字段类型 */
ALTER TABLE`derivative_transaction` MODIFY COLUMN `trade_date` DATETIME;
ALTER TABLE`derivative_transaction_history` MODIFY COLUMN `trade_date` DATETIME;
ALTER TABLE`derivative_transaction` MODIFY COLUMN `commission` double DEFAULT NULL;
ALTER TABLE`derivative_transaction_history` MODIFY COLUMN `commission` double DEFAULT NULL;
/* 创建新字段 */
ALTER TABLE `derivative_transaction` 
ADD COLUMN `position_type_id` INT(11) DEFAULT NULL AFTER `product_id`;
ALTER TABLE `derivative_transaction_history` 
ADD COLUMN `position_type_id` INT(11) DEFAULT NULL AFTER `product_id`;
/* 创建新外键 */
ALTER TABLE `derivative_transaction`  
ADD CONSTRAINT `derivative_transaction_position_type_id` FOREIGN KEY (`position_type_id`) REFERENCES `item` (`id`);
/* 删除多余字段 */
ALTER TABLE `derivative_transaction` DROP COLUMN `position_type`;
ALTER TABLE `derivative_transaction_history` DROP COLUMN `position_type`;
/* 新增基础数据 */
INSERT INTO item_group(`group_name`,`group_desc`)
VALUES('Derivative Trading Type', '衍生品交易买卖');

INSERT INTO item_group(`group_name`,`group_desc`)
VALUES('Derivative Position Type', '衍生品交易开平');

INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Buy' `name`, '买入' description
FROM `item_group` g
WHERE g.`group_name` = 'Derivative Trading Type';

INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Sell' `name`, '卖出' description
FROM `item_group` g
WHERE g.`group_name` = 'Derivative Trading Type';

INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Open Position' `name`, '开仓' description
FROM `item_group` g
WHERE g.`group_name` = 'Derivative Position Type';

INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Close Position' `name`, '平仓' description
FROM `item_group` g
WHERE g.`group_name` = 'Derivative Position Type';