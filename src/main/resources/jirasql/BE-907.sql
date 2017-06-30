CREATE TABLE `tsi_swap_history` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `swap_date` date DEFAULT NULL,
  `swap_value` double DEFAULT NULL,
  `tsi_swap_id` int(11) DEFAULT NULL,
  `version` int(11) DEFAULT NULL,
  `update_user_id` int(11) DEFAULT NULL,
  `update_date` datetime DEFAULT NULL,
  `operation_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
)