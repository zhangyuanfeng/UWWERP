SELECT
		disport_declaration.resource_id as 'PORT_ID',
		TRIM(
			GROUP_CONCAT(`port`.`name` SEPARATOR '/')
		) AS 'DISPORT',
		TRIM(
			GROUP_CONCAT(
				company_agent.company_code SEPARATOR '/'
			)
		) AS 'Agent',
		TRIM(
			GROUP_CONCAT(
				company_agent_nominator.company_code SEPARATOR '/'
			)
		) AS 'Agent_Nominator'
	FROM
		disport_declaration
	LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
	LEFT JOIN company company_agent ON company_agent.id = disport_declaration.disport_agent
	LEFT JOIN company company_agent_nominator ON company_agent_nominator.id = disport_declaration.agent_nominator
	GROUP BY
		disport_declaration.resource_id