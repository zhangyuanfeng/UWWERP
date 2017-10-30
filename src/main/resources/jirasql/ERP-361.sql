CREATE TABLE `rmb_hkd` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `date` datetime DEFAULT NULL,
  `buying_rate` double DEFAULT NULL,
  `selling_rate` double DEFAULT NULL,
  `middle_rate` double DEFAULT NULL,
  `safe_middle_rate` double DEFAULT NULL,
  PRIMARY KEY (`id`)
);

INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'RMB-HKD数据文件夹路径' `name`, 'D:\\Control' description
FROM `item_group` g
WHERE g.`group_name` = 'Folder';