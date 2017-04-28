SELECT * FROM (SELECT
	contractall.counterparty_name AS 'BUYER',
	contractresource.resource_ref AS 'B_REF',
	commodity.cn_name AS 'B_GRADE',
	contractresource.quantity AS 'B_QTY',
	contractall.ship_name AS 'TRANSPORT',
	contractall.dwt AS 'DWT',
	contractall.ship_parameters AS 'PARAMETERS_OF_TRANSPORT',
	bls.issue_date AS 'ISSUE_DATE',
	bls.issue_weight AS 'ISSUE_WEIGHT',
	contractall.ship_dynamic AS 'TRANSPORT_DYNAMICS',
	contractall.additional_remarks AS 'REMARKS',
	contractresource.price_short_form AS 'B_PRICE_SHORT_FORM',
	cs_price.`name` AS 'B_INCOTERMS',
	contractresource.latest_lc_date AS 'B_latest_lc_date',
	lc.lc_date AS 'B_LC_ISSUE_DATE',
	lc.lc_issue_bank AS 'B_LC_ISSUE_BANK',
	TRIM(
		CONCAT(
			CASE
			WHEN lc.positive_tolerance IS NOT NULL THEN
				CONCAT('+', lc.positive_tolerance)
			ELSE
				''
			END,
			'/',
			CASE
		WHEN lc.negative_tolerance IS NOT NULL THEN
			CONCAT('-', lc.negative_tolerance)
		ELSE
			''
		END
		)
	) AS 'B_tolerance',
	lc.lc_amount AS 'B_LC_AMOUNT',
	lc.lc_reference AS 'B_LC_REFERENCE',
	lc.expiry_date_desc AS 'B_LC_EXPIRY_DATE',
	lc.due_date AS 'B_DUE_DATE',
	CASE
WHEN lc.doc_recive_date IS NOT NULL THEN
	'Y'
ELSE
	'N'
END AS 'B_DOC_Presentation_Status',
 FORMAT(
	provisional_payment.amount / bls.issue_weight,
	2
) AS 'B_Provisional_Unit_Price',
 FORMAT(
	provisional_payment.amount,
	2
) AS 'B_Provisional_Amount_Cost',
 FORMAT(
	adjustment_payment.amount / bls.issue_weight,
	2
) AS 'B_Adjustment_Unit_Price',
 FORMAT(
	adjustment_payment.amount,
	2
) AS 'B_Adjustment_Amount_Cost',
 FORMAT(
	final_payment.amount / bls.issue_weight,
	2
) AS 'B_Final_Unit_Price',
 FORMAT(ddstate.amount, 2) AS 'B_Demurrage_Dispatch_Amount',
 FORMAT(final_payment.amount, 2) AS 'B_Final_Amount_Cost',
 contractall.Shipment_Fee AS 'B_Shipment_Fee',
 FORMAT(port_charge.amount, 2) AS 'B_Port_Charge',
 csidTocpid.SELLER,
 csidTocpid.S_QTY,
 csidTocpid.S_Laycan_Date,
 csidTocpid.S_PRICE_SHORT_FORM,
 csidTocpid.S_INCOTERMS,
 csidTocpid.S_latest_lc_date,
 csidTocpid.S_LC_ISSUE_DATE,
 csidTocpid.S_LC_EXPIRY_DATE,
 csidTocpid.S_LC_AMOUNT,
 csidTocpid.S_tolerance,
 csidTocpid.S_Provisional_Amount_Cost,
 csidTocpid.S_Provisional_Unit_Price,
 csidTocpid.S_Adjustment_Term,
 csidTocpid.S_Adjustment_Status,
 csidTocpid.S_DHL_No,
 csidTocpid.S_Adjustment_Unit_Price,
 csidTocpid.S_Provisional_Status,
 csidTocpid.S_Adjustment_Amount_Cost,
 csidTocpid.S_Final_Unit_Price,
 csidTocpid.S_Final_Term,
 csidTocpid.S_Demurrage_Dispatch_Amount,
 csidTocpid.S_Final_Amount_Cost,
 csidTocpid.S_Final_Status,
 csidTocpid.S_Shipment_Fee,
 csidTocpid.S_Port_Charge,
 ship_agent.port_name AS 'DISPORT',
 ship_agent.agent AS 'Agent',
 ship_agent.agent_nominator AS 'Agent_Nominator',
 contractall.NOR AS 'NOR',
 contractall.Discharge_Finish_Date AS 'Discharge_Finish_Date',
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
FROM
	contractresource /*合同相关信息*/
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.ship_parameters AS 'ship_parameters',
		shipcse.dwt,
		ship_dynamic.ship_dynamic AS 'ship_dynamic',
		ship_nor.detail AS 'NOR',
		ship_disport_over.event_time AS 'Discharge_Finish_Date',
		shipmentFee.amount AS 'Shipment_Fee'
	FROM
		contract /*Shipment Fee运费差*/
	LEFT JOIN (
		SELECT
			contract_cost.contract_id,
			contract_cost.amount
		FROM
			contract_cost
		WHERE
			contract_cost.cost_status = 129
		AND contract_cost.cost_type = 31
	) shipmentFee ON shipmentFee.contract_id = contract.id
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
	) AS shipcse ON contract.id = shipcse.contract_id /*船舶动态*/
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
		GROUP BY contract_shipment_event.contract_id
	) ship_dynamic ON ship_dynamic.contract_id = contract.id /*NOR*/
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			contract_shipment_event.detail
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 211
	) ship_nor ON ship_nor.contract_id = contract.id /*卸货完毕日期*/
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			contract_shipment_event.event_time
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 210
	) ship_disport_over ON ship_disport_over.contract_id = contract.id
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
) bls ON bls.resource_id = contractresource.id /*成交方式*/
LEFT JOIN item cs_price ON cs_price.id = contractresource.incoterms_id /*开证情况*/
LEFT JOIN (
	SELECT
		cr.id AS contractresource_id,
		cr.counterparty_resource,
		lcdate.due_date,
		lcdate.doc_recive_date,
		lcdate.positive_tolerance,
		lcdate.negative_tolerance,
		lcdate.lc_date,
		lcdate.lc_issue_bank,
		lcdate.lc_amount,
		lcdate.lc_reference,
		lcdate.expiry_date_desc
	FROM
		contractresource cr
	INNER JOIN (
		SELECT
			lc.lc_date,
			lc.lc_amount,
			lc.lc_reference,
			lc.expiry_date_desc,
			lc.due_date,
			lc.doc_recive_date,
			lc.positive_tolerance,
			lc.negative_tolerance,
			lrm.resource_id,
			company.company_code AS 'lc_issue_bank'
		FROM
			letterofcredit lc
		INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
		LEFT JOIN company ON company.id = lc.issue_bank_id
		GROUP BY
			lrm.resource_id
	) lcdate ON lcdate.resource_id = cr.id
	GROUP BY
		cr.id
) lc ON contractresource.id = lc.contractresource_id /*首款金额*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 29
	GROUP BY
		contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id /*二次费用*/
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
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id /*尾款费用*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 144
	GROUP BY
		contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id /*滞速遣*/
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
) ddstate ON ddstate.contractresource_id = contractresource.id /*港存费*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 92
	GROUP BY
		contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id /*销售资源对应的采购counterparty*/
LEFT JOIN (
	SELECT
		cpidTocsid.counterparty_resource AS 'cpidTocsid',
		contractall.counterparty_name AS 'SELLER',
		contractresource.quantity AS 'S_QTY',
		TRIM(
			CONCAT(
				contractresource.laycan_start_date,
				'To',
				contractresource.laycan_end_date
			)
		) AS 'S_Laycan_Date',
		contractresource.price_short_form AS 'S_PRICE_SHORT_FORM',
		cs_price.`name` AS 'S_INCOTERMS',
		contractresource.latest_lc_date AS 'S_latest_lc_date',
		lc.lc_date AS 'S_LC_ISSUE_DATE',
		lc.expiry_date_desc AS 'S_LC_EXPIRY_DATE',
		lc.lc_amount AS 'S_LC_AMOUNT',
		TRIM(
			CONCAT(
				CASE
				WHEN lc.positive_tolerance IS NOT NULL THEN
					CONCAT('+', lc.positive_tolerance)
				ELSE
					''
				END,
				'/',
				CASE
			WHEN lc.negative_tolerance IS NOT NULL THEN
				CONCAT('-', lc.negative_tolerance)
			ELSE
				''
			END
			)
		) AS 'S_tolerance',
		FORMAT(
			provisional_payment.amount,
			2
		) AS 'S_Provisional_Amount_Cost',
		FORMAT(
			provisional_payment.amount / bls.issue_weight,
			2
		) AS 'S_Provisional_Unit_Price',
		contractall.dhl_no AS 'S_DHL_No',
		FORMAT(
			adjustment_payment.amount / bls.issue_weight,
			2
		) AS 'S_Adjustment_Unit_Price',
		provisional_payment.payment_description AS 'S_Provisional_Status',
		FORMAT(
			adjustment_payment.amount,
			2
		) AS 'S_Adjustment_Amount_Cost',
		adjustment_payment.payment_term AS 'S_Adjustment_Term',
		adjustment_payment.payment_description AS 'S_Adjustment_Status',
		FORMAT(
			final_payment.amount / bls.issue_weight,
			2
		) AS 'S_Final_Unit_Price',
		final_payment.payment_term AS 'S_Final_Term',
		FORMAT(ddstate.amount, 2) AS 'S_Demurrage_Dispatch_Amount',
		FORMAT(final_payment.amount, 2) AS 'S_Final_Amount_Cost',
		final_payment.payment_description AS 'S_Final_Status',
		contractall.Shipment_Fee AS 'S_Shipment_Fee',
		FORMAT(port_charge.amount, 2) AS 'S_Port_Charge'
	FROM
		contractresource /*合同相关信息*/
	LEFT JOIN (
		SELECT
			contract.*, company.company_code AS 'counterparty_name',
			shipcse.ship_name AS 'ship_name',
			shipcse.ship_parameters AS 'ship_parameters',
			shipcse.dwt,
			ship_dynamic.ship_dynamic AS 'ship_dynamic',
			dhl.dhl_no,
			shipmentFee.amount AS 'Shipment_Fee'
		FROM
			contract /*Shipment Fee运费差*/
		LEFT JOIN (
			SELECT
				contract_cost.contract_id,
				contract_cost.amount
			FROM
				contract_cost
			WHERE
				contract_cost.cost_status = 129
			AND contract_cost.cost_type = 31
		) shipmentFee ON shipmentFee.contract_id = contract.id /*首款DHL No*/
		LEFT JOIN (
			SELECT
				bl_transfer.contract_id,
				bl_transfer.dhl_no
			FROM
				bl_transfer
			WHERE
				bl_transfer.`status` = 263
		) dhl ON dhl.contract_id = contract.id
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
		) AS shipcse ON contract.id = shipcse.contract_id /*船舶动态*/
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
			GROUP BY contract_shipment_event.contract_id
		) ship_dynamic ON ship_dynamic.contract_id = contract.id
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
	) bls ON bls.resource_id = contractresource.id /*成交方式*/
	LEFT JOIN item cs_price ON cs_price.id = contractresource.incoterms_id /*开证情况*/
	LEFT JOIN (
		SELECT
			cr.id AS contractresource_id,
			cr.counterparty_resource,
			lcdate.due_date,
			lcdate.doc_recive_date,
			lcdate.positive_tolerance,
			lcdate.negative_tolerance,
			lcdate.lc_date,
			lcdate.lc_issue_bank,
			lcdate.lc_amount,
			lcdate.lc_reference,
			lcdate.expiry_date_desc
		FROM
			contractresource cr
		INNER JOIN (
			SELECT
				lc.lc_date,
				lc.lc_amount,
				lc.lc_reference,
				lc.expiry_date_desc,
				lc.due_date,
				lc.doc_recive_date,
				lc.positive_tolerance,
				lc.negative_tolerance,
				lrm.resource_id,
				company.company_code AS 'lc_issue_bank'
			FROM
				letterofcredit lc
			INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
			LEFT JOIN company ON company.id = lc.issue_bank_id
			GROUP BY
				lrm.resource_id
		) lcdate ON lcdate.resource_id = cr.id
		GROUP BY
			cr.id
	) lc ON contractresource.id = lc.contractresource_id /*首款金额*/
	LEFT JOIN (
		SELECT
			contractresource_id,
			amount,
			invoice_payment.payment_description AS payment_description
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
		WHERE
			contract_cost.cost_status = 129
		AND contract_cost.cost_type = 29
		AND contractresource_id IS NOT NULL
		GROUP BY
			contractresource_id
	) provisional_payment ON provisional_payment.contractresource_id = contractresource.id /*二次费用*/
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
	) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id /*尾款费用*/
	LEFT JOIN (
		SELECT
			contractresource_id,
			amount,
			invoice_payment.payment_term,
			invoice_payment.payment_description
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
		AND contract_cost.cost_type = 144
		AND contractresource_id IS NOT NULL
		GROUP BY
			contractresource_id
	) final_payment ON final_payment.contractresource_id = contractresource.id /*滞速遣*/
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
	) ddstate ON ddstate.contractresource_id = contractresource.id /*港存费*/
	LEFT JOIN (
		SELECT
			contractresource_id,
			amount
		FROM
			contract_cost
		WHERE
			contract_cost.cost_status = 129
		AND contract_cost.cost_type = 92
		GROUP BY
			contractresource_id
	) port_charge ON port_charge.contractresource_id = contractresource.id /*cpidTocsid*/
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
		/*contractall.role_id = 2
AND */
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
	csidTocpid.B_REF,
	csidTocpid.B_GRADE,
	csidTocpid.B_QTY,
	csidTocpid.TRANSPORT,
	csidTocpid.DWT,
	csidTocpid.PARAMETERS_OF_TRANSPORT,
	csidTocpid.ISSUE_DATE,
	csidTocpid.ISSUE_WEIGHT,
	csidTocpid.TRANSPORT_DYNAMICS,
	csidTocpid.REMARKS,
	csidTocpid.B_PRICE_SHORT_FORM,
	csidTocpid.B_INCOTERMS,
	csidTocpid.B_latest_lc_date,
	csidTocpid.B_LC_ISSUE_DATE,
	csidTocpid.B_LC_ISSUE_BANK,
	csidTocpid.B_tolerance,
	csidTocpid.B_LC_AMOUNT,
	csidTocpid.B_LC_REFERENCE,
	csidTocpid.B_LC_EXPIRY_DATE,
	csidTocpid.B_DUE_DATE,
	csidTocpid.B_DOC_Presentation_Status,
	csidTocpid.B_Provisional_Unit_Price,
	csidTocpid.B_Provisional_Amount_Cost,
	csidTocpid.B_Adjustment_Unit_Price,
	csidTocpid.B_Adjustment_Amount_Cost,
	csidTocpid.B_Final_Unit_Price,
	csidTocpid.B_Demurrage_Dispatch_Amount,
	csidTocpid.B_Final_Amount_Cost,
	csidTocpid.B_Shipment_Fee,
	csidTocpid.B_Port_Charge,
	contractall.counterparty_name AS 'SELLER',
	contractresource.quantity AS 'S_QTY',
	TRIM(CONCAT(contractresource.laycan_start_date,'To',contractresource.laycan_end_date)) AS 'S_Laycan_Date',
	contractresource.price_short_form AS 'S_PRICE_SHORT_FORM',
	cs_price.`name` AS 'S_INCOTERMS',
	contractresource.latest_lc_date AS 'S_latest_lc_date',
	lc.lc_date AS 'S_LC_ISSUE_DATE',
	lc.expiry_date_desc AS 'S_LC_EXPIRY_DATE',
	lc.lc_amount AS 'S_LC_AMOUNT',
	TRIM(
		CONCAT(
			CASE WHEN lc.positive_tolerance IS NOT NULL THEN CONCAT('+',lc.positive_tolerance) ELSE '' END,
			'/',
			CASE WHEN lc.negative_tolerance IS NOT NULL THEN CONCAT('-',lc.negative_tolerance) ELSE '' END
		)
	) AS 'S_tolerance',
	FORMAT(provisional_payment.amount,2) AS 'S_Provisional_Amount_Cost',
	FORMAT(
		provisional_payment.amount / bls.issue_weight,
		2
	) AS 'S_Provisional_Unit_Price',
	contractall.dhl_no AS 'S_DHL_No',
	provisional_payment.payment_description AS 'S_Provisional_Status',
	FORMAT(
		adjustment_payment.amount / bls.issue_weight,
		2
	) AS 'S_Adjustment_Unit_Price',
	FORMAT(adjustment_payment.amount,2) AS 'S_Adjustment_Amount_Cost',
	adjustment_payment.payment_term AS 'S_Adjustment_Term',
	adjustment_payment.payment_description AS 'S_Adjustment_Status',
	FORMAT(
		final_payment.amount / bls.issue_weight,
		2
	) AS 'S_Final_Unit_Price',
	final_payment.payment_term AS 'S_Final_Term',
	FORMAT(ddstate.amount,2) AS 'S_Demurrage_Dispatch_Amount',
	FORMAT(final_payment.amount,2) AS 'S_Final_Amount_Cost',
	final_payment.payment_description AS 'S_Final_Status',
	contractall.Shipment_Fee AS 'S_Shipment_Fee',
	FORMAT(port_charge.amount,2) AS 'S_Port_Charge',
	csidTocpid.DISPORT,
	csidTocpid.Agent,
	csidTocpid.Agent_Nominator,
	csidTocpid.NOR,
	csidTocpid.Discharge_Finish_Date,
	csidTocpid.FE,
	csidTocpid.SI,
	csidTocpid.AL,
	csidTocpid.P,
	csidTocpid.S,
	csidTocpid.H2O,
	csidTocpid.B_latest_ciq_date
FROM
	contractresource 
/*合同相关信息*/
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.ship_parameters AS 'ship_parameters',
		shipcse.dwt,
		ship_dynamic.ship_dynamic AS 'ship_dynamic',
		ship_nor.detail AS 'NOR',
		ship_disport_over.event_time AS 'Discharge_Finish_Date',
		dhl.dhl_no,
		shipmentFee.amount AS 'Shipment_Fee'
	FROM
		contract
	/*Shipment Fee运费差*/	
	LEFT JOIN (
		SELECT contract_cost.contract_id,contract_cost.amount
		FROM contract_cost 
		WHERE contract_cost.cost_status=129 AND contract_cost.cost_type=31
	) shipmentFee ON shipmentFee.contract_id=contract.id
	INNER JOIN company ON company.id = contract.counterparty_id 
	/*首款DHL No*/
	LEFT JOIN (
		SELECT bl_transfer.contract_id,bl_transfer.dhl_no
		FROM bl_transfer
		WHERE bl_transfer.`status`=263
	) dhl ON dhl.contract_id=contract.id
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
/*船舶动态*/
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
		GROUP BY contract_shipment_event.contract_id
	) ship_dynamic ON ship_dynamic.contract_id = contract.id
	/*NOR*/
	LEFT JOIN (
			SELECT contract_shipment_event.contract_id,contract_shipment_event.detail
			FROM
				contract_shipment_event
			WHERE
				contract_shipment_event.event_id = 211
	) ship_nor ON ship_nor.contract_id = contract.id
	/*卸货完毕日期*/
	LEFT JOIN (
			SELECT
				contract_shipment_event.contract_id,contract_shipment_event.event_time
			FROM
				contract_shipment_event
			WHERE
				contract_shipment_event.event_id = 210
	) ship_disport_over ON ship_disport_over.contract_id = contract.id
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
/*成交方式*/
LEFT JOIN item cs_price ON cs_price.id=contractresource.incoterms_id
/*开证情况*/
LEFT JOIN (
	SELECT
		cr.id AS contractresource_id,
		cr.counterparty_resource,
		lcdate.due_date,
		lcdate.doc_recive_date,
		lcdate.lc_date,
		lcdate.lc_issue_bank,
		lcdate.lc_amount,
		lcdate.lc_reference,
		lcdate.positive_tolerance,
		lcdate.negative_tolerance,
		lcdate.expiry_date_desc
	FROM
		contractresource cr
	INNER JOIN (
		SELECT
			lc.lc_date,
			lc.lc_amount,
			lc.lc_reference,
			lc.expiry_date_desc,
			lc.due_date,
			lc.doc_recive_date,
			lc.positive_tolerance,
			lc.negative_tolerance,
			lrm.resource_id,
			company.company_code AS 'lc_issue_bank'
		FROM
			letterofcredit lc
		INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
		LEFT JOIN company ON company.id=lc.issue_bank_id
		GROUP BY
			lrm.resource_id
	) lcdate ON lcdate.resource_id = cr.id
	GROUP BY
		cr.id
) lc ON contractresource.id = lc.contractresource_id
/*首款金额*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount,
		invoice_payment.payment_description AS payment_description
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
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 29 AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id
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
/*尾款费用*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount,
		invoice_payment.payment_term,
		invoice_payment.payment_description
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
	AND contract_cost.cost_type = 144
	AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id
/*滞速遣*/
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
/*港存费*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 92
	GROUP BY
		contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id
/*采购资源对应的销售counterparty*/
LEFT JOIN (
	SELECT 
	cpidTocsid.ci AS 'cpidTocsid',
	contractall.counterparty_name AS 'BUYER',
	contractresource.resource_ref AS 'B_REF',
	commodity.cn_name AS 'B_GRADE',
	contractresource.quantity AS 'B_QTY',
	contractall.ship_name AS 'TRANSPORT',
	contractall.ship_parameters AS 'PARAMETERS_OF_TRANSPORT',
	bls.issue_weight AS 'ISSUE_WEIGHT',
	contractall.dwt AS 'DWT',
	bls.issue_date AS 'ISSUE_DATE',
	contractall.ship_dynamic AS 'TRANSPORT_DYNAMICS',
	contractall.additional_remarks AS 'REMARKS',
	contractresource.price_short_form AS 'B_PRICE_SHORT_FORM',
	cs_price.`name` AS 'B_INCOTERMS',
	contractresource.latest_lc_date AS 'B_latest_lc_date',
	lc.lc_date AS 'B_LC_ISSUE_DATE',
	lc.lc_issue_bank AS 'B_LC_ISSUE_BANK',
	TRIM(
		CONCAT(
			CASE WHEN lc.positive_tolerance IS NOT NULL THEN CONCAT('+',lc.positive_tolerance) ELSE '' END,
			'/',
			CASE WHEN lc.negative_tolerance IS NOT NULL THEN CONCAT('-',lc.negative_tolerance) ELSE '' END
		)
	) AS 'B_tolerance',
	lc.lc_amount AS 'B_LC_AMOUNT',
	lc.lc_reference AS 'B_LC_REFERENCE',
	lc.expiry_date_desc AS 'B_LC_EXPIRY_DATE',
	lc.due_date AS 'B_DUE_DATE',
	CASE WHEN lc.doc_recive_date IS NOT NULL THEN 'Y' ELSE 'N' END AS 'B_DOC_Presentation_Status',
	FORMAT(
		provisional_payment.amount / bls.issue_weight,
		2
	) AS 'B_Provisional_Unit_Price',
	FORMAT(provisional_payment.amount,2) AS 'B_Provisional_Amount_Cost',
	FORMAT(
		adjustment_payment.amount/ bls.issue_weight,
		2
	) AS 'B_Adjustment_Unit_Price',
	FORMAT(adjustment_payment.amount,2) AS 'B_Adjustment_Amount_Cost',
	FORMAT(
		final_payment.amount / bls.issue_weight,
		2
	) AS 'B_Final_Unit_Price',
	FORMAT(ddstate.amount,2) AS 'B_Demurrage_Dispatch_Amount',
	FORMAT(final_payment.amount,2) AS 'B_Final_Amount_Cost',
	contractall.Shipment_Fee AS 'B_Shipment_Fee',
	FORMAT(port_charge.amount,2) AS 'B_Port_Charge',
	ship_agent.port_name AS 'DISPORT',
	ship_agent.agent AS 'Agent',
	ship_agent.agent_nominator AS 'Agent_Nominator',
	contractall.NOR AS 'NOR',
	contractall.Discharge_Finish_Date AS 'Discharge_Finish_Date',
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
		shipcse.ship_parameters AS 'ship_parameters',
		shipcse.dwt,
		ship_dynamic.ship_dynamic AS 'ship_dynamic',
		ship_nor.detail AS 'NOR',
		ship_disport_over.event_time AS 'Discharge_Finish_Date',
		shipmentFee.amount AS 'Shipment_Fee'
	FROM
		contract
	/*Shipment Fee运费差*/	
	LEFT JOIN (
		SELECT contract_cost.contract_id,contract_cost.amount
		FROM contract_cost 
		WHERE contract_cost.cost_status=129 AND contract_cost.cost_type=31
	) shipmentFee ON shipmentFee.contract_id=contract.id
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
/*船舶动态*/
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
		GROUP BY contract_shipment_event.contract_id
	) ship_dynamic ON ship_dynamic.contract_id = contract.id
/*NOR*/
LEFT JOIN (
		SELECT contract_shipment_event.contract_id,contract_shipment_event.detail
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 211
) ship_nor ON ship_nor.contract_id = contract.id
/*卸货完毕日期*/
LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,contract_shipment_event.event_time
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 210
) ship_disport_over ON ship_disport_over.contract_id = contract.id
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
/*成交方式*/
LEFT JOIN item cs_price ON cs_price.id=contractresource.incoterms_id
/*开证情况*/
LEFT JOIN (
	SELECT
		cr.id AS contractresource_id,
		cr.counterparty_resource,
		lcdate.due_date,
		lcdate.doc_recive_date,
		lcdate.positive_tolerance,
		lcdate.negative_tolerance,
		lcdate.lc_date,
		lcdate.lc_issue_bank,
		lcdate.lc_amount,
		lcdate.lc_reference,
		lcdate.expiry_date_desc
	FROM
		contractresource cr
	INNER JOIN (
		SELECT
			lc.lc_date,
			lc.lc_amount,
			lc.lc_reference,
			lc.expiry_date_desc,
			lc.due_date,
			lc.doc_recive_date,
			lc.positive_tolerance,
			lc.negative_tolerance,
			lrm.resource_id,company.company_code AS 'lc_issue_bank'
		FROM
			letterofcredit lc
		INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
		LEFT JOIN company ON company.id=lc.issue_bank_id
		GROUP BY
			lrm.resource_id
	) lcdate ON lcdate.resource_id = cr.id
	GROUP BY
		cr.id
) lc ON contractresource.id = lc.contractresource_id
/*首款金额*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 29
	GROUP BY
		contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id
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
/*尾款费用*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 144
	GROUP BY
		contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id
/*滞速遣*/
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
/*港存费*/
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 92
	GROUP BY
		contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id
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
) operation ORDER BY operation.B_REF DESC,operation.BUYER,operation.B_GRADE