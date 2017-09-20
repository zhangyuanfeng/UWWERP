INSERT INTO item_group (`group_name`, `group_desc`) VALUES ('BL Status', '提单状态');


INSERT INTO item (`group_id`, `name`, `description`) SELECT id, 'Usable', '可用的' FROM item_group WHERE group_name = 'BL Status';
INSERT INTO item (`group_id`, `name`, `description`) SELECT id, 'Pending Approval', '审批中' FROM item_group WHERE group_name = 'BL Status';
INSERT INTO item (`group_id`, `name`, `description`) SELECT id, 'InTransit', '交接中' FROM item_group WHERE group_name = 'BL Status';
INSERT INTO item (`group_id`, `name`, `description`) SELECT id, 'Completed', '完成的' FROM item_group WHERE group_name = 'BL Status';


DROP TABLE IF EXISTS `bl_pool`;
CREATE TABLE `bl_pool` (
  `id` int(11) NOT NULL,
  `bl_id` int(11) NOT NULL,
  `status_id` int(11) NOT NULL,
  PRIMARY KEY (`id`)
);

DROP TABLE IF EXISTS `bl_pool_history`;
CREATE TABLE `bl_pool_history` (
  `id` int(11) NOT NULL,
  `bl_id` int(11) NOT NULL,
  `bl_pool_id` int(11) DEFAULT NULL,
  `status_id` int(11) NOT NULL,
  `version` int(11) DEFAULT NULL,
  `update_user_id` int(11) DEFAULT NULL,
  `update_date` datetime DEFAULT NULL,
  `operation_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

-- 数据初始化

INSERT INTO bl_pool (bl_id, status_id)
SELECT 
	d.lading_bill_id,
	m.id
	
FROM (
	-- 避免一个提单被添加多次
	SELECT 
		tm.lading_bill_id,
		CASE
			WHEN s.name = 'Pending Approve' THEN 'Pending Approval'
			WHEN s.name = 'Approved' THEN 'InTransit'
			WHEN s.name = 'Send' THEN 'InTransit'
			WHEN s.name = 'Costomer Recived' THEN 'Completed'
			WHEN s.name = 'Rejected' THEN 'Usable'
		ELSE NULL	END status_name
	FROM bl_transfer t
	LEFT JOIN item s on s.id = t.status
	LEFT JOIN bl_transfer_mapping tm on tm.bl_transfer_id = t.id
	GROUP BY tm.lading_bill_id	
)d
LEFT JOIN (
	SELECT 
	i.id, i.name
	FROM item i 
	LEFT JOIN item_group g on g.id = i.group_id
	where g.group_name = 'BL Status'
)m on m.name = d.status_name;

-- 权限
INSERT INTO function_menu_def (`menu_view_name`, `level`, `basic_function`) VALUES ( 'contractBLPoolView', '2', '0');

INSERT INTO user_menu_access (`user_id`, `function_id`, `access_flag`) 
SELECT u.id, f.function_id, 1
FROM `user` u
LEFT JOIN (
	SELECT f.id AS function_id FROM function_menu_def f 
	WHERE f.menu_view_name = 'contractBLPoolView'
)f on 1=1;
