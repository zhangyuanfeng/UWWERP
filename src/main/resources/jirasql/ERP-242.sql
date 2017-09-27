INSERT INTO item(group_id,name)
SELECT g.`id`AS group_id,'Market Index Attachment'
FROM `item_group` g
WHERE g.`group_name` = 'Attachment Type';