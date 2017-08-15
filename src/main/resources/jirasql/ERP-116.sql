INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Swap数据文件夹路径' `name`, 'D:\\Swap' description
FROM `item_group` g
WHERE g.`group_name` = 'Folder';