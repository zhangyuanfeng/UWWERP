INSERT INTO item(group_id,name)
SELECT g.`id`AS group_id,'MT'
FROM `item_group` g
WHERE g.`group_name` = 'Attachment Type';