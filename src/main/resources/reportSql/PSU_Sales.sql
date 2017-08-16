SELECT
	contractresource.id AS 'ID',
	contractall.cost_center_name AS 'COST_CONTER',
	commodity.cn_name AS 'GRADE',
	contractall.ship_name AS 'TRANSPORT',
	contractall.dwt AS 'DWT',
	contractall.ship_parameters AS 'PARAMETERS_OF_TRANSPORT',
	bls.issue_date AS 'ISSUE_DATE',
	bls.issue_weight AS 'ISSUE_WEIGHT',
	contractall.ship_dynamic AS 'TRANSPORT_DYNAMICS',
	contractall.additional_remarks AS 'REMARKS',
	ship_agent.port_name AS 'DISPORT',
	ship_agent.agent AS 'Agent',
	ship_agent.agent_nominator AS 'Agent_Nominator',
	contractall.NOR AS 'NOR',
	contractall.Discharge_Finish_Date AS 'Discharge_Finish_Date'
FROM
	contractresource
INNER JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		company_team.team_name AS 'cost_center_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.ship_parameters AS 'ship_parameters',
		shipcse.dwt,
		ship_dynamic.ship_dynamic AS 'ship_dynamic',
		ship_nor.detail AS 'NOR',
		ship_disport_over.event_time AS 'Discharge_Finish_Date',
		shipmentFee.amount AS 'Shipment_Fee'
	FROM
		contract
	LEFT JOIN (
		SELECT
			contract_cost.contract_id,
			contract_cost.amount
		FROM
			contract_cost
		WHERE
			(contract_cost.cost_status = 129 or contract_cost.cost_status = 374 )
		AND contract_cost.cost_type = 31
	) shipmentFee ON shipmentFee.contract_id = contract.id
	INNER JOIN company ON company.id = contract.regard_counterparty_id
	INNER JOIN company_team ON company_team.id = contract.cost_center
	LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contract_id
			),
			ship.`name` AS 'ship_name',
			ship.parameters AS 'ship_parameters',
			ship.dwt
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
		ORDER BY
			contract_shipment_event.contract_id
	) AS shipcse ON contract.id = shipcse.contract_id
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			TRIM(
				CONCAT(
					contract_shipment_event.event_time,
					'  ',
					contract_shipment_event.detail
				)
			) AS 'ship_dynamic'
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 224
		GROUP BY
			contract_shipment_event.contract_id
	) ship_dynamic ON ship_dynamic.contract_id = contract.id /*NOR*/
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			contract_shipment_event.detail
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 211
	) ship_nor ON ship_nor.contract_id = contract.id
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			contract_shipment_event.event_time
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 210
	) ship_disport_over ON ship_disport_over.contract_id = contract.id
	WHERE
		contract.role_id = 1
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
	SELECT
		disport_declaration.resource_id,
		TRIM(
			GROUP_CONCAT(`port`.`name` SEPARATOR '/')
		) AS 'port_name',
		TRIM(
			GROUP_CONCAT(
				company_agent.company_code SEPARATOR '/'
			)
		) AS 'agent',
		TRIM(
			GROUP_CONCAT(
				company_agent_nominator.company_code SEPARATOR '/'
			)
		) AS 'agent_nominator'
	FROM
		disport_declaration
	LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
	LEFT JOIN company company_agent ON company_agent.id = disport_declaration.disport_agent
	LEFT JOIN company company_agent_nominator ON company_agent_nominator.id = disport_declaration.agent_nominator
	GROUP BY
		disport_declaration.resource_id
) ship_agent ON ship_agent.resource_id = contractresource.id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT
		issue_date,
		SUM(weight) AS issue_weight,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id
ORDER BY contractresource.id DESC