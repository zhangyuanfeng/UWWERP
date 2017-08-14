SELECT
	resource_ref AS RESOURCE_REF,
	CASE contract.role_id
WHEN 1 THEN
	'IMPORT'
ELSE
	'EXPORT'
END AS 'IMPORT&EXPORT',
 shipcse.ship_name AS VESSEL_NAME,
 commodity.cn_name AS GRADE,
 bls.issue_date AS ISSUE_DATE,
 bls.issue_weight AS ISSUE_WEIGHT,
 balance_payment.amount AS BALANCE_PAYMENT,
 bpstate.bpdescription AS STATE_DESCRIPTION,
 ddstate.amount AS Demurrage_Dispatch_Amount,
 ddstate.invoice_description AS Demurrage_Dispatch_STATE,
 settlement_party.company_name AS Settlement_Party,
 contractresource.price_short_form AS Price_Short_Form,
 FORMAT(
	balance_payment.amount / bls.issue_weight,
	2
) AS Provisional_Unit_Price,
 contractresource.price_formula AS 'REMARK',
 contract_operation_user.company_name AS Operation_User,
 contract_port.portname AS DISPORT,
 contract_port.companyname AS DISPORT_AGENT
FROM
	contractresource
LEFT JOIN contract ON contract.id = contractresource.contract_id
LEFT JOIN (
	SELECT
		ship.`name` AS 'ship_name',
		contract_shipment_event.contractresource_id,
		contract_shipment_event.contract_id
	FROM
		contract_shipment_event
	INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
	WHERE
		contract_shipment_event.event_id = 170
) AS shipcse ON contractresource.id = shipcse.contractresource_id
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
		(contract_cost.cost_status = 129 or contract_cost.cost_status = 374 )
	AND contract_cost.cost_type = 144
	GROUP BY
		contractresource_id
) balance_payment ON balance_payment.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*, TRIM(
			GROUP_CONCAT(t.descriptionss)
		) AS bpdescription
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				contract_cost.id,
				contract_cost.cost_type,
				item.description AS cost_description,
				invoice_payment.description AS invoice_description,
				invoice_payment.payment_description AS payment_description,
				CONCAT(
					item.description,
					':',
					CONCAT_WS(
						'/',
						CASE
					WHEN invoice_payment.description IS NULL THEN
						'Pending invoice'
					ELSE
						invoice_payment.description
					END,
					invoice_payment.payment_description
					)
				) AS descriptionss
			FROM
				contract_cost
			LEFT JOIN (
				SELECT
					contract_invoice_detail.cost_id,
					item.description,
					payment.description AS payment_description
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
								contract_payment.update_time
							FROM
								contract_payment
							INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
							LEFT JOIN item ON item.id = contract_payment.payment_status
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
										contract_payment.update_time
									FROM
										contract_payment
									INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
									LEFT JOIN item ON item.id = contract_payment.payment_status
								) t2
							WHERE
								t2.contract_invoice_id = t1.contract_invoice_id
							AND t2.update_time > t1.update_time
						)
				) payment ON payment.contract_invoice_id = contract_invoice.id
				GROUP BY
					contract_invoice_detail.cost_id
			) invoice_payment ON invoice_payment.cost_id = contract_cost.id
			LEFT JOIN item ON item.id = contract_cost.cost_type
		) t
	WHERE
		t.cost_type = 29
	OR t.cost_type = 142
	OR t.cost_type = 144
	GROUP BY
		t.contractresource_id
) bpstate ON bpstate.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract_cost.contractresource_id,
		contract_cost.id,
		contract_cost.amount,
		contract_cost.cost_type,
		item.description AS cost_description,
		invoice_payment.description AS invoice_description
	FROM
		contract_cost
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			item.description
		FROM
			contract_invoice
		LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
		LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
		GROUP BY
			contract_invoice_detail.cost_id
	) invoice_payment ON invoice_payment.cost_id = contract_cost.id
	LEFT JOIN item ON item.id = contract_cost.cost_type
	WHERE
		contract_cost.cost_type = 251
	GROUP BY
		contract_cost.contractresource_id
) ddstate ON ddstate.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract_cost.contractresource_id,
		contract_cost.id,
		company.company_name
	FROM
		contract_cost
	INNER JOIN company ON company.id = contract_cost.counterparty_id
	GROUP BY
		contract_cost.contractresource_id
) settlement_party ON settlement_party.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		company.company_name
	FROM
		contract
	INNER JOIN company ON company.id = contract.operation_user_id
	GROUP BY
		contract.id
) contract_operation_user ON contract_operation_user.id = contractresource.contract_id
LEFT JOIN (
	SELECT
		disport_declaration.resource_id,
		TRIM(
			GROUP_CONCAT(company.company_name)
		) AS companyname,
		TRIM(GROUP_CONCAT(cp.`name`)) AS portname
	FROM
		disport_declaration
	LEFT JOIN company ON company.id = disport_declaration.disport_agent
	LEFT JOIN (
		SELECT
			contractresource.id,
			`port`.`name`
		FROM
			contractresource
		LEFT JOIN `port` ON `port`.id = contractresource.discharging_port_id
	) cp ON cp.id = disport_declaration.resource_id
	GROUP BY
		disport_declaration.resource_id
) contract_port ON contract_port.resource_id = contractresource.id