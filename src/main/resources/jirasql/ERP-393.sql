-- payment新增状态类型 Pending Cancel
INSERT INTO item (`group_id`, `name`, `description`) VALUES ('28', 'Pending Cancel', '审批取消');

-- 初始化默认数据
INSERT INTO activiti_control (
	process_name,
	team_id,
	flow_name
) SELECT
	'LCPaymentCancel',
	team_id,
	'LCPaymentCancel'
FROM
	activiti_control
GROUP BY
	team_id;

INSERT INTO activiti_control (
	process_name,
	team_id,
	flow_name
) SELECT
	'TTPaymentCancel',
	team_id,
	'TTPaymentCancel'
FROM
	activiti_control
GROUP BY
	team_id;