SELECT DISTINCT
	contractresource.id AS 'ID',
	SUBSTR(contractresource.resource_ref,2,4) AS 'resouce_month',
	contractall.cost_center_name AS 'COST_CONTER',
	contractall.counterparty_name AS 'SELLER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	shipevent.eventName AS 'VESSELMOV',
	DATE_FORMAT(shipevent.eventTime,'%Y%m%d') AS 'VESSELMOVDATE',
	commodity.description AS 'COMGROUP',
	shipcse.ship_name AS 'VESSEL_NAME'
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
	AND contract_status.active_resource_flag > 1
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
		*
	FROM
		(
			SELECT
				contract.id,
				contract.contract_id,
				contract.counterparty_id,
				contract.operation_user_id,
				contract.payment_term_id,
				contract.profit_center_id,
				contractresource.id AS ci,
				contractresource.counterparty_resource,
				contract.regard_counterparty_id,
				company.company_name AS username,
				contractresource.price_short_form AS buyPSF,
				contract_status.status_name AS 'ExpCrt_Status'
			FROM
				contract
			INNER JOIN contractresource ON contractresource.contract_id = contract.id
			LEFT JOIN company ON company.id = contract.regard_counterparty_id
			LEFT JOIN contract_status ON contract_status.id = contract.status_id
			WHERE
				contract.role_id = 2
			AND £¨contract_status.active_resource_flag > 1 or contract_status.id = 7 )
			AND contractresource.counterparty_resource IS NOT NULL
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						contract.id,
						contractresource.id AS ci,
						contractresource.counterparty_resource,
						contract.regard_counterparty_id,
						company.company_name AS username,
						contractresource.price_short_form AS buyPSF
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
					LEFT JOIN company ON company.id = contract.regard_counterparty_id
					WHERE
						contract.role_id = 2
					AND contractresource.counterparty_resource IS NOT NULL
				) t2
			WHERE
				t2.counterparty_resource = t1.ci
		)
) cpidTocsid ON cpidTocsid.counterparty_resource = contractresource.id
AND cpidTocsid.counterparty_resource IS NOT NULL
LEFT JOIN (
	SELECT
		id,
		'1' AS LC_STATUS
	FROM
		contractresource AS export_res
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				lc_resource_mapping AS export_lc_map
			LEFT JOIN letterofcredit exportLC ON exportLC.id = export_lc_map.lc_id
			WHERE
				exportLC.status_id IN (
					121,
					122,
					149,
					150,
					254,
					376,
					378
				)
			AND export_lc_map.resource_id = export_res.id
		)
) AS export_lc ON export_lc.id = cpidTocsid.ci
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