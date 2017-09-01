DROP TABLE IF EXISTS table_colume_property;
DROP TABLE IF EXISTS table_colume_name;
DROP TABLE IF EXISTS table_name;

DROP TABLE IF EXISTS `personalize_table`;
CREATE TABLE `personalize_table` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `code` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

DROP TABLE IF EXISTS `personalize_column`;
CREATE TABLE `personalize_column` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `personalize_table_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

DROP TABLE IF EXISTS `personalize_configure`;
CREATE TABLE `personalize_configure` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `personalize_column_id` int(11) DEFAULT NULL,
  `is_collapsed` int(11) DEFAULT NULL,
  `width` int(11) DEFAULT NULL,
  `order_no` int(11) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);