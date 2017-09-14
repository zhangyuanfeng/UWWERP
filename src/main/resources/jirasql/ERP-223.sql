INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'Arrival Notice' `name`, 'Arrival Notice' description
FROM `item_group` g
WHERE g.`group_name` = 'Attachment Type';