SELECT DISTINCT
	contractresource.id AS 'ID',
  SUBSTR(contractresource.resource_ref,2,4) AS 'resouce_month',
	contractall.contract_id,
	contractall.cost_center_name AS 'COST_CONTER',
	contractall.counterparty_name AS 'SELLER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	CONCAT(
		shipevent.eventName,
		DATE_FORMAT(shipevent.eventTime,'%Y%m%d')
	) AS 'VESSELMOV',
	commodity.description AS 'COMGROUP',
	CASE
WHEN bls.issue_date IS NOT NULL THEN
	bls.issue_weight
ELSE
	contractresource.quantity
END AS 'IMPORT_QTY',
 shipcse.ship_name AS 'VESSEL_NAME',
 shipcse.IS_OLDENDORFF_SHIP,
 bls.issue_date AS 'ISSUE_DATE',
 CASE
WHEN contractresource.laycan_start_date IS NOT NULL THEN
	TRIM(
		CONCAT(
			DATE_FORMAT(
				contractresource.laycan_start_date,
				'%y%m%d'
			),
			'-',
			DATE_FORMAT(
				contractresource.laycan_end_date,
				'%y%m%d'
			)
		)
	)
ELSE
	TRIM(
		DATE_FORMAT(
			contractresource.latest_shipment_date,
			'%y%m%d'
		)
	)
END AS 'SELL_Laycan_Date',
 ciq.`name` portName,
 ciq.ciq_fe,
 ciq.ciq_s,
 ciq.ciq_h2o,
 ciq.ciq_p,
 ciq.ciq_al,
 ciq.ciq_si
FROM
	contractresource
INNER JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		company_team.team_name AS 'cost_center_name',
		contract_status.status_name AS 'ImpCrt_Status'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN contract_status ON contract_status.id = contract.status_id
	WHERE
		contract.role_id = 1
	AND contract_status.active_resource_flag > 0
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contractresource_id
			),
			ship.`name` AS 'ship_name',
			CASE WHEN sc.company_code = 'OLDENDORFF' THEN '1' ELSE '0' END AS 'IS_OLDENDORFF_SHIP', 
			ship.parameters AS 'ship_parameters',
			ship.dwt
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		INNER JOIN company sc ON sc.id = ship.owner_id
		WHERE
			contract_shipment_event.event_id = 170
		ORDER BY
			contract_shipment_event.contract_id
	) AS shipcse ON contractresource.id = shipcse.contractresource_id
LEFT JOIN contract crt ON crt.id = contractresource.contract_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT
		id,
		'1' AS LC_STATUS
	FROM
		contractresource AS import_res
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				lc_resource_mapping AS import_lc_map
			LEFT JOIN letterofcredit importLC ON importLC.id = import_lc_map.lc_id
			WHERE
				importLC.status_id IN (
					121,
					122,
					149,
					150,
					254,
					376,
					378
				)
			AND import_lc_map.resource_id = import_res.id
		)
) AS import_lc ON import_lc.id = contractresource.id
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
LEFT JOIN (
	SELECT
		t.contractresource_id,
		max(item.description) AS eventName,
		max(event_time) AS eventTime
	FROM
		contract_shipment_event
	LEFT JOIN (
		SELECT
			contractresource_id,
			max(event_time) AS eventTime
		FROM
			contract_shipment_event
		WHERE
			event_id = 224
		GROUP BY
			contractresource_id
	) t ON t.contractresource_id = contract_shipment_event.contractresource_id
	LEFT JOIN item ON item.id = contract_shipment_event.subevent_type
	WHERE
		contract_shipment_event.event_time = t.eventTime
	AND contract_shipment_event.event_id = 224
	GROUP BY
		t.contractresource_id
) shipevent ON contractresource.id = shipevent.contractresource_id
LEFT JOIN (
	SELECT
		counterparty_resource,`name`,
		round(
			AVG(
				CASE
				WHEN rc.component_id = 2 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_fe',
		round(
			AVG(
				CASE
				WHEN rc.component_id = 3 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_s',
		round(
			AVG(
				CASE
				WHEN rc.component_id = 9 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_h2o',
		round(
			AVG(
				CASE
				WHEN rc.component_id = 10 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_p',
		round(
			AVG(
				CASE
				WHEN rc.component_id = 11 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_al',
		round(
			AVG(
				CASE
				WHEN rc.component_id = 12 THEN
					rc.`value`
				END
			),
			4
		) AS 'ciq_si'
	FROM
	(select component_id,`value`,case when contractresource.counterparty_resource is null then contractresource.id else contractresource.counterparty_resource end counterparty_resource,
	`port`.shortname `name` from 
	resource_component rc
	LEFT JOIN disport_declaration dd on rc.dd_id = dd.id
	LEFT JOIN contractresource on rc.contractresource_id = contractresource.id
	LEFT JOIN `port` on `port`.id = dd.port_id
	WHERE
		rc.component_value_stage LIKE '%|DISPORT|%'
	AND rc.component_id IN (2, 3, 9, 10, 11, 12)) rc
	GROUP BY
		counterparty_resource,rc.`name`
) ciq ON ciq.counterparty_resource = contractresource.id