SELECT DISTINCT
	contractresource.id AS 'id',
	SUBSTR(contractresource.resource_ref,2,4) AS 'resouceMonth',
	contractall.cost_center_name AS 'costCenter',
	contractall.counterparty_name AS 'seller',
	contractresource.resource_ref AS 'sctrref',
	shipcse.ship_name AS 'vesselName',
	cpidTocsid.username AS 'buyer',
   CONCAT(ROUND(buy_fd.count,2))  'buyerfd',
   CONCAT(ROUND(buy_lt.count,2))  'buyerlaytime',
   CONCAT(ROUND(sell_fd.count,2))  'sellerfd',
   CONCAT(ROUND(sell_lt.count,2))  'sellerlaytime',
	disport.portname 'disport', report_comment.key_comment 'keyComment', DATE_FORMAT(shipevent.eventTime,'%Y%m%d') AS 'nor',
	report_completed.key_comment AS 'keyCompleted'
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
	AND contract_status.active_resource_flag >= 0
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
			AND (contract_status.active_resource_flag > 1 or contract_status.id = 7 )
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
LEFT JOIN (select disport_declaration.resource_id,GROUP_CONCAT(port.shortname SEPARATOR '/') as portname from disport_declaration
LEFT JOIN port on `port`.id = disport_declaration.port_id GROUP BY disport_declaration.resource_id) disport ON disport.resource_id = cpidTocsid.ci
LEFT JOIN (select contractresource_id, avg(unit_price) AS count from contract_cost
where cost_type in (288) AND cost_status != 131 group by contractresource_id) buy_fd ON buy_fd.contractresource_id = contractresource.id
LEFT JOIN (select contractresource_id, sum(case when cost_type = 251 then amount else amount*-1 end)  AS count from contract_cost
where cost_type in (251,290) AND cost_status != 131 group by contractresource_id) buy_lt ON buy_lt.contractresource_id = contractresource.id
LEFT JOIN (select contractresource_id, avg(unit_price) AS count from contract_cost
where cost_type in (288) AND cost_status != 131 group by contractresource_id) sell_fd ON sell_fd.contractresource_id = cpidTocsid.ci
LEFT JOIN (select contractresource_id, sum(case when cost_type = 251 then amount else amount*-1 end) AS count from contract_cost
where cost_type in (251,290) AND cost_status != 131 group by contractresource_id) sell_lt ON sell_lt.contractresource_id = cpidTocsid.ci
LEFT JOIN report_comment ON report_name = 'Vessel Laycan' AND 
key_name = concat(contractresource.resource_ref,case when cpidTocsid.username is null then 'NoSale' else cpidTocsid.username end)
LEFT JOIN report_comment AS report_completed ON report_completed.report_name = 'Vessel Laycan Completed' AND 
report_completed.key_name = concat(contractresource.resource_ref,case when cpidTocsid.username is null then 'NoSale' else cpidTocsid.username end)
LEFT JOIN (
	SELECT
		t.contractresource_id,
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
			event_id = 224 AND subevent_type = 211
		GROUP BY
			contractresource_id
	) t ON t.contractresource_id = contract_shipment_event.contractresource_id
	LEFT JOIN item ON item.id = contract_shipment_event.subevent_type
	WHERE
		contract_shipment_event.event_time = t.eventTime
	AND contract_shipment_event.event_id = 224
	AND contract_shipment_event.subevent_type = 211
	GROUP BY
		t.contractresource_id
) shipevent ON contractresource.id = shipevent.contractresource_id