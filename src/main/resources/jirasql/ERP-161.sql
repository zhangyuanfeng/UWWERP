INSERT INTO item(`group_id`,`name`,`description`)
SELECT g.`id` group_id, 'ETA Deviation Point' `name`, '' description
FROM `item_group` g
WHERE g.`group_name` = 'Vessel Movement Type';