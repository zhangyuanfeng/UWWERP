INSERT INTO item(id, group_id, name, description) VALUES (354, 35,'Shipping Manager','航运管理员'),
(355, 35,'Marketing Manager','市场管理员');

/*新增字段：ship 1:航运数据*/
ALTER TABLE `price_index` ADD COLUMN `ship` int(1) DEFAULT NULL;
ALTER TABLE `price_index_history` ADD COLUMN `ship` int(1) DEFAULT NULL AFTER `index_code`;

/*新增team：PSU综合部航运数据审批*/
INSERT INTO `company_team`(`cost_center`, `department_id`, `team_name`)
SELECT tm.cost_center, tm.department_id, tm.team_name
FROM (
SELECT CONCAT(d.`department_code`, LPAD(t.num + 1, 2 , 0)) cost_center, d.`id` department_id, CONCAT(c.`team_name`, '航运数据审批') team_name
FROM `company_team` c
LEFT OUTER JOIN `company_department` d ON c.`department_id` = d.`id`
LEFT OUTER JOIN (
	SELECT `department_id` id, COUNT(`department_id`) num FROM `company_team` GROUP BY `department_id`
	) t ON d.`id` = t.id
WHERE c.`team_name` = 'PSU综合部'
) AS tm;
/*新增team：PSU综合部市场数据审批*/
INSERT INTO `company_team`(`cost_center`, `department_id`, `team_name`)
SELECT tm.cost_center, tm.department_id, tm.team_name
FROM (
SELECT CONCAT(d.`department_code`, LPAD(t.num + 1, 2 , 0)) cost_center, d.`id` department_id, CONCAT(c.`team_name`, '市场数据审批') team_name
FROM `company_team` c
LEFT OUTER JOIN `company_department` d ON c.`department_id` = d.`id`
LEFT OUTER JOIN (
	SELECT `department_id` id, COUNT(`department_id`) num FROM `company_team` GROUP BY `department_id`
	) t ON d.`id` = t.id
WHERE c.`team_name` = 'PSU综合部'
) AS tm;