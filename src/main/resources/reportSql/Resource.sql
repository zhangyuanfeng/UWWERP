SELECT * FROM (SELECT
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
 ship_agent.port_name AS 'DISPORT',
 CASE
WHEN load_fe.contract_id IS NOT NULL THEN
	load_fe.`value`
ELSE
	FE_DISCHARGE.`value`
END AS FE,
 CASE
WHEN load_si.contract_id IS NOT NULL THEN
	load_si.`value`
ELSE
	SI_DISCHARGE.`value`
END AS SI,
 CASE
WHEN load_al.contract_id IS NOT NULL THEN
	load_al.`value`
ELSE
	AL_DISCHARGE.`value`
END AS AL,
 CASE
WHEN load_p.contract_id IS NOT NULL THEN
	load_p.`value`
ELSE
	P_DISCHARGE.`value`
END AS P,
 CASE
WHEN load_s.contract_id IS NOT NULL THEN
	load_s.`value`
ELSE
	S_DISCHARGE.`value`
END AS S,
 CASE
WHEN load_h2o.contract_id IS NOT NULL THEN
	load_h2o.`value`
ELSE
	H2O_DISCHARGE.`value`
END AS H2O
FROM
	contractresource /*合同相关信息*/
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.dwt
	FROM
		contract 
	INNER JOIN company ON company.id = contract.counterparty_id /*船名*/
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
) contractall ON contractresource.contract_id = contractall.id /*船代信息*/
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
) ship_agent ON ship_agent.resource_id = contractresource.id /*资源品种*/
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id /*提单*/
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
) bls ON bls.resource_id = contractresource.id   /*二次费用*/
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
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id  /*销售资源对应的采购counterparty*/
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
		contractresource /*合同相关信息*/
	LEFT JOIN (
		SELECT
			contract.*, company.company_code AS 'counterparty_name',
			shipcse.ship_name AS 'ship_name',
			shipcse.dwt
		FROM
			contract
		INNER JOIN company ON company.id = contract.counterparty_id /*船名*/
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
	) contractall ON contractresource.contract_id = contractall.id /*资源品种*/
	LEFT JOIN commodity ON commodity.id = contractresource.commodity_id /*提单*/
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
	) bls ON bls.resource_id = contractresource.id  /*二次费用*/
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
) csidTocpid ON csidTocpid.cpidTocsid = contractresource.id /*主要元素*/
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 2
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 2
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS FE_DISCHARGE ON FE_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 12
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 12
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS SI_DISCHARGE ON SI_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 11
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 11
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS AL_DISCHARGE ON AL_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 10
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 10
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS P_DISCHARGE ON P_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 3
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 3
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS S_DISCHARGE ON S_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 9
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 9
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS H2O_DISCHARGE ON H2O_DISCHARGE.contractresource_id = contractresource.id /*Load value*/
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 2
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_fe ON load_fe.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 12
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_si ON load_si.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 11
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_al ON load_al.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 10
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_p ON load_p.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 3
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_s ON load_s.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 9
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_h2o ON load_h2o.contractresource_id = contractresource.id
WHERE
	contractall.role_id = 1

UNION


SELECT
	csidTocpid.BUYER,
	csidTocpid.SCTRREF,
	csidTocpid.GRADE,
	csidTocpid.IMPORT_QTY,
	csidTocpid.VESSEL_NAME,
	csidTocpid.DWT,
	csidTocpid.ISSUE_DATE,
	csidTocpid.BUY_PRICE_SHORT_FORM,
	csidTocpid.BUY_Adjustment_Unit_Price,
	contractall.counterparty_name AS 'SELLER',
	contractresource.quantity AS 'SELL_QTY',
	TRIM(CONCAT(contractresource.laycan_start_date,'To',contractresource.laycan_end_date)) AS 'SELL_Laycan_Date',
	contractresource.price_short_form AS 'SELL_PRICE_SHORT_FORM',
	csidTocpid.DISPORT,
	csidTocpid.FE,
	csidTocpid.SI,
	csidTocpid.AL,
	csidTocpid.P,
	csidTocpid.S,
	csidTocpid.H2O
FROM
	contractresource 
/*合同相关信息*/
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.dwt
	FROM
		contract
	INNER JOIN company ON company.id = contract.counterparty_id 
	/*船名*/
	LEFT JOIN (
		SELECT
			DISTINCT(contract_shipment_event.contract_id),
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
/*资源品种*/
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id 
/*提单*/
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
/*二次费用*/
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
					term.name AS 'payment_term',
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
					term.name AS 'payment_term',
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
	AND contract_cost.cost_type = 142 AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
/*采购资源对应的销售counterparty*/
LEFT JOIN (
	SELECT 
	cpidTocsid.ci AS 'cpidTocsid',
	contractall.counterparty_name AS 'BUYER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	contractresource.quantity AS 'IMPORT_QTY',
	contractall.ship_name AS 'VESSEL_NAME',
	bls.issue_weight AS 'ISSUE_WEIGHT',
	contractall.dwt AS 'DWT',
	bls.issue_date AS 'ISSUE_DATE',
	contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
	FORMAT(
		adjustment_payment.amount/ bls.issue_weight,
		2
	) AS 'BUY_Adjustment_Unit_Price',
	FORMAT(adjustment_payment.amount,2) AS 'B_Adjustment_Amount_Cost',
	ship_agent.port_name AS 'DISPORT',
	ship_agent.agent AS 'Agent',
	ship_agent.agent_nominator AS 'Agent_Nominator',
	CASE
	WHEN load_fe.contract_id IS NOT NULL THEN
		load_fe.`value`
	ELSE
		FE_DISCHARGE.`value`
	END AS FE,
	 CASE
	WHEN load_si.contract_id IS NOT NULL THEN
		load_si.`value`
	ELSE
		SI_DISCHARGE.`value`
	END AS SI,
	 CASE
	WHEN load_al.contract_id IS NOT NULL THEN
		load_al.`value`
	ELSE
		AL_DISCHARGE.`value`
	END AS AL,
	 CASE
	WHEN load_p.contract_id IS NOT NULL THEN
		load_p.`value`
	ELSE
		P_DISCHARGE.`value`
	END AS P,
	 CASE
	WHEN load_s.contract_id IS NOT NULL THEN
		load_s.`value`
	ELSE
		S_DISCHARGE.`value`
	END AS S,
	 CASE
	WHEN load_h2o.contract_id IS NOT NULL THEN
		load_h2o.`value`
	ELSE
		H2O_DISCHARGE.`value`
	END AS H2O,
	contractresource.latest_ciq_date AS 'B_latest_ciq_date'
 FROM contractresource
/*合同相关信息*/
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.dwt
	FROM
		contract
	INNER JOIN company ON company.id = contract.counterparty_id 
/*船名*/
	LEFT JOIN (
		SELECT
			DISTINCT(contract_shipment_event.contract_id),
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
/*船代信息*/
LEFT JOIN (
	SELECT disport_declaration.resource_id,
	TRIM(GROUP_CONCAT(`port`.`name` SEPARATOR '/')) AS 'port_name',
	TRIM(GROUP_CONCAT(company_agent.company_code SEPARATOR '/')) AS 'agent',
	TRIM(GROUP_CONCAT(company_agent_nominator.company_code SEPARATOR '/')) AS 'agent_nominator'
	FROM disport_declaration
	LEFT JOIN `port` ON `port`.id=disport_declaration.port_id
	LEFT JOIN company company_agent ON company_agent.id=disport_declaration.disport_agent
	LEFT JOIN company company_agent_nominator ON company_agent_nominator.id=disport_declaration.agent_nominator
	GROUP BY disport_declaration.resource_id
) ship_agent ON ship_agent.resource_id=contractresource.id
/*资源品种*/
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id 
/*提单*/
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
/*二次费用*/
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
/*cpidTocsid*/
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
			WHERE contract.role_id=2 AND contractresource.counterparty_resource IS NULL
		) t1
	WHERE NOT	EXISTS (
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
					WHERE contract.role_id=2 AND contractresource.counterparty_resource IS NULL
				) t2
			WHERE
				t2.counterparty_resource = t1.ci 
		)
) cpidTocsid ON cpidTocsid.counterparty_resource=contractresource.id
/*主要元素*/
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 2
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 2
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS FE_DISCHARGE ON FE_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 12
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 12
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS SI_DISCHARGE ON SI_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 11
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 11
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS AL_DISCHARGE ON AL_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 10
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 10
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS P_DISCHARGE ON P_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 3
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 3
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS S_DISCHARGE ON S_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 9
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 9
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS H2O_DISCHARGE ON H2O_DISCHARGE.contractresource_id = contractresource.id
/*Load value*/
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 2
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_fe ON load_fe.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 12
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_si ON load_si.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 11
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_al ON load_al.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 10
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_p ON load_p.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 3
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_s ON load_s.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
		pi.index_code,
		rc.`value`
	FROM
		resource_component rc
	LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
	INNER JOIN (
		SELECT
			price_index.id,
			price_index.index_code
		FROM
			price_index
	) pi ON rc.component_id = pi.id
	WHERE
		rc.component_id = 9
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_name LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_h2o ON load_h2o.contractresource_id = contractresource.id
WHERE contractresource.id IN (
SELECT counterparty_map.counterparty_resource FROM (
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
			WHERE contract.role_id=2 AND contractresource.counterparty_resource IS NULL
		) t1
	WHERE NOT	EXISTS (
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
					WHERE contract.role_id=2 AND contractresource.counterparty_resource IS NULL
				) t2
			WHERE
				t2.counterparty_resource = t1.ci 
		)
	) AS counterparty_map
)
) csidTocpid ON csidTocpid.cpidTocsid = contractresource.id
WHERE
	contractall.role_id = 2
) operation ORDER BY operation.SCTRREF DESC,operation.BUYER,operation.GRADE