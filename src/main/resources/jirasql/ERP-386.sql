-- 更新状态
UPDATE item SET name = 'Received', description = '收到的' WHERE group_id = 80 AND name = 'Usable';
-- 新增状态
INSERT INTO item (`group_id`, `name`, `description`) VALUES ('80', 'Ready For Collection', '等待揽收');

-- 修复语句
UPDATE bl_pool SET status_id = (SELECT id FROM item where group_id = 80 AND `name` = 'Completed') 
WHERE status_id =  (SELECT id FROM item where group_id = 80 AND `name` = 'InTransit') ;

-- 去掉无效状态
DELETE FROM item WHERE group_id = 80 AND `name` = 'InTransit'
