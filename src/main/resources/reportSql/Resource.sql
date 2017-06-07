SELECT
	contractresource.id AS 'ID',
	contractall.counterparty_name AS 'BUYER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	contractresource.quantity AS 'IMPORT_QTY',
	contractall.ship_name AS 'VESSEL_NAME',
	contractall.dwt AS 'DWT',
	bls.issue_date AS 'ISSUE_DATE',
	contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
 FORMAT(
	adjustment_payment.amount / bls.issue_weight,
	2
) AS 'BUY_Adjustment_Unit_Price',
 csidTocpid.SELLER,
 csidTocpid.SELL_QTY,
 csidTocpid.SELL_Laycan_Date,
 csidTocpid.SELL_PRICE_SHORT_FORM,
 ship_agent.port_name AS 'DISPORT'
FROM
	contractresource 
INNER JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.dwt
	FROM
		contract 
	INNER JOIN company ON company.id = contract.counterparty_id 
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
 		ORDER BY contract_shipment_event.contract_id
	) AS shipcse ON contract.id = shipcse.contract_id 
	WHERE  contract.role_id = 1
) contractall ON contractresource.contract_id = contractall.id 
LEFT JOIN (
	SELECT
		contractresource.counterparty_resource,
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
	LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id
	LEFT JOIN company company_agent ON company_agent.id = disport_declaration.disport_agent
	LEFT JOIN company company_agent_nominator ON company_agent_nominator.id = disport_declaration.agent_nominator
	GROUP BY
		disport_declaration.resource_id
) ship_agent ON ship_agent.counterparty_resource = contractresource.id 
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
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 142
	GROUP BY
		contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id  
LEFT JOIN (
	SELECT
		cpidTocsid.counterparty_resource AS 'cpidTocsid',
		contractall.counterparty_name AS 'SELLER',
		contractresource.quantity AS 'SELL_QTY',
		TRIM(
			CONCAT(
				contractresource.laycan_start_date,
				'To',
				contractresource.laycan_end_date
			)
		) AS 'SELL_Laycan_Date',
		contractresource.price_short_form AS 'SELL_PRICE_SHORT_FORM',
		FORMAT(
			adjustment_payment.amount / bls.issue_weight,
			2
		) AS 'S_Adjustment_Unit_Price',
		FORMAT(
			adjustment_payment.amount,
			2
		) AS 'S_Adjustment_Amount_Cost',
		adjustment_payment.payment_term AS 'S_Adjustment_Term',
		adjustment_payment.payment_description AS 'S_Adjustment_Status'
	FROM
		contractresource 
	LEFT JOIN (
		SELECT
			contract.*, company.company_code AS 'counterparty_name',
			shipcse.ship_name AS 'ship_name',
			shipcse.dwt
		FROM
			contract
		INNER JOIN company ON company.id = contract.counterparty_id 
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
		) AS shipcse ON contract.id = shipcse.contract_id
	) contractall ON contractresource.contract_id = contractall.id 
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
	LEFT JOIN (
		SELECT
			contractresource_id,
			amount,
			invoice_payment.payment_description,
			invoice_payment.payment_term
		FROM
			contract_cost
		LEFT JOIN (
			SELECT
				contract_invoice_detail.cost_id,
				item.description,
				payment.description AS payment_description,
				payment.payment_term AS 'payment_term'
			FROM
				contract_invoice
			LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
			LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
			LEFT JOIN (
				SELECT
					*
				FROM
					(
						SELECT
							contract_payment_detail.contract_invoice_id,
							item.description,
							term. NAME AS 'payment_term',
							contract_payment.update_time
						FROM
							contract_payment
						INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
						LEFT JOIN item ON item.id = contract_payment.payment_status
						LEFT JOIN item term ON term.id = contract_payment.payment_term
					) t1
				WHERE
					NOT EXISTS (
						SELECT
							*
						FROM
							(
								SELECT
									contract_payment_detail.contract_invoice_id,
									item.description,
									term. NAME AS 'payment_term',
									contract_payment.update_time
								FROM
									contract_payment
								INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
								LEFT JOIN item ON item.id = contract_payment.payment_status
								LEFT JOIN item term ON term.id = contract_payment.payment_term
							) t2
						WHERE
							t2.contract_invoice_id = t1.contract_invoice_id
						AND t2.update_time > t1.update_time
					)
			) payment ON payment.contract_invoice_id = contract_invoice.id
			GROUP BY
				contract_invoice_detail.cost_id
		) invoice_payment ON invoice_payment.cost_id = contract_cost.id
		WHERE
			contract_cost.cost_status = 129
		AND contract_cost.cost_type = 142
		AND contractresource_id IS NOT NULL
		GROUP BY
			contractresource_id
	) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id /*cpidTocsid*/
	LEFT JOIN (
		SELECT
			*
		FROM
			(
				SELECT
					contract.id,
					contractresource.id AS ci,
					contractresource.counterparty_resource,
					contract.counterparty_id,
					company.company_name AS username,
					contractresource.price_short_form AS buyPSF
				FROM
					contract
				INNER JOIN contractresource ON contractresource.contract_id = contract.id
				LEFT JOIN company ON company.id = contract.counterparty_id
				WHERE
					contract.role_id = 2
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
							contract.counterparty_id,
							company.company_name AS username,
							contractresource.price_short_form AS buyPSF
						FROM
							contract
						INNER JOIN contractresource ON contractresource.contract_id = contract.id
						LEFT JOIN company ON company.id = contract.counterparty_id
						WHERE
							contract.role_id = 2
						AND contractresource.counterparty_resource IS NOT NULL
					) t2
				WHERE
					t2.counterparty_resource = t1.ci
			)
	) cpidTocsid ON cpidTocsid.ci = contractresource.id
	WHERE
		contractresource.id IN (
			SELECT
				counterparty_map.ci
			FROM
				(
					SELECT
						*
					FROM
						(
							SELECT
								contract.id,
								contractresource.id AS ci,
								contractresource.counterparty_resource,
								contract.counterparty_id,
								company.company_name AS username,
								contractresource.price_short_form AS buyPSF
							FROM
								contract
							INNER JOIN contractresource ON contractresource.contract_id = contract.id
							LEFT JOIN company ON company.id = contract.counterparty_id
							WHERE
								contract.role_id = 2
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
										contract.counterparty_id,
										company.company_name AS username,
										contractresource.price_short_form AS buyPSF
									FROM
										contract
									INNER JOIN contractresource ON contractresource.contract_id = contract.id
									LEFT JOIN company ON company.id = contract.counterparty_id
									WHERE
										contract.role_id = 2
									AND contractresource.counterparty_resource IS NOT NULL
								) t2
							WHERE
								t2.counterparty_resource = t1.ci
						)
				) AS counterparty_map
		)
) csidTocpid ON csidTocpid.cpidTocsid = contractresource.id 