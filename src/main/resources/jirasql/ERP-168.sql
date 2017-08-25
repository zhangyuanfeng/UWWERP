INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Stock数据文件夹路径' `name`, 'D:\\Stock' description
FROM `item_group` g
WHERE g.`group_name` = 'Folder';

CREATE TABLE `derivative_stock_balance_history` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `trade_date` datetime DEFAULT NULL,
  `account_id` int(11) DEFAULT NULL,
  `total_amount` double DEFAULT NULL,
  `cash_amount` double DEFAULT NULL,
  `stock_amount` double DEFAULT NULL,
  `unreal_profit_amount` double DEFAULT NULL,
  `real_profit_amount` double DEFAULT NULL,
  `derivative_stock_balance_id` int(11) DEFAULT NULL,
  `version` int(11) DEFAULT NULL,
  `update_user_id` int(11) DEFAULT NULL,
  `update_date` datetime DEFAULT NULL,
  `operation_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

CREATE TABLE `derivative_stock_balance_detail_history` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `trade_date` datetime DEFAULT NULL,
  `account_id` int(11) DEFAULT NULL,
  `product_id` int(11) DEFAULT NULL,
  `lot` int(11) DEFAULT NULL,
  `profit_amount` double DEFAULT NULL,
  `profit_percent` double DEFAULT NULL,
  `market_amount` double DEFAULT NULL,
  `market_price` double DEFAULT NULL,
  `cost_price` double DEFAULT NULL,
  `derivative_stock_balance_detail_id` int(11) DEFAULT NULL,
  `version` int(11) DEFAULT NULL,
  `update_user_id` int(11) DEFAULT NULL,
  `update_date` datetime DEFAULT NULL,
  `operation_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

CREATE TABLE `derivative_future_group_balance_history` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `trade_date` datetime DEFAULT NULL,
  `future_group` int(11) DEFAULT NULL,
  `total_gross_profit` double DEFAULT NULL,
  `total_cost` double DEFAULT NULL,
  `total_net_profit` double DEFAULT NULL,
  `today_gross_profit` double DEFAULT NULL,
  `today_cost` double DEFAULT NULL,
  `derivative_future_group_balance_id` int(11) DEFAULT NULL,
  `version` int(11) DEFAULT NULL,
  `update_user_id` int(11) DEFAULT NULL,
  `update_date` datetime DEFAULT NULL,
  `operation_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);