-- 'contractBLPoolView' 以24为准
UPDATE user_menu_access SET function_id = 24 WHERE function_id = 26;

DELETE FROM user_menu_access WHERE id in (
SELECT a.id
FROM (
	SELECT id, COUNT(id) AS num FROM user_menu_access where function_id = 24 GROUP BY user_id
) a 
WHERE a.num >1);
DELETE FROM function_menu_def WHERE id = 26;

-- 'messageView' 以25为准
UPDATE user_menu_access SET function_id = 25 WHERE function_id = 27;

DELETE FROM user_menu_access WHERE id in (
SELECT a.id
FROM (
	SELECT id, COUNT(id) AS num FROM user_menu_access where function_id = 25 GROUP BY user_id
) a 
WHERE a.num >1);

DELETE FROM function_menu_def WHERE id = 27;
