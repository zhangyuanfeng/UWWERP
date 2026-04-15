SELECT
	*
FROM
	(
		SELECT
			cr.*, cid.cost_id,
			cc.contractresource_id,
			ci.Invoice_Party,
			ci.invoice_ref,
			ci.invoice_ref AS 'Inv_No.',
			ci.tid AS 'Inv_Type',
			ci.create_date AS 'Inv_Date',ci.Payment_Mode,
			CASE
		WHEN ABS(ci.Outstanding) < 0.01 THEN
		'Settled'
		ELSE CASE WHEN ci.Settled_Value > 0 THEN 'Partial Settled'
		ELSE
			(
			CASE
			WHEN ci.invoice_status_id in (61,62) THEN
				'PendingIssue'
			WHEN ci.invoice_status_id = 63 THEN
				'Approved'
			WHEN ci.invoice_status_id in (64,152,153,154) THEN
				'Complete'
			END
			)
		END END AS 'Status',
		CASE
		WHEN ci.payment_role = 192 THEN 0 - ci.amount
		ELSE ci.amount
		END AS 'Inv_Value',
		ci.supplier_invoice_number AS 'Supplier_Inv',
		ci.Settled_Value AS 'Settled_Value',
		GROUP_CONCAT(
			DISTINCT (ci.Settled_Date) SEPARATOR '/'
		) AS 'Settled_Date',
		CASE WHEN ci.payment_role = 192 THEN ROUND(0 - ci.Outstanding,2)
		ELSE ROUND(ci.Outstanding,2) 
		END AS 'Outstanding',cid.fd_amount,cid.laytime_amount,
		CASE cid.payment_due_date WHEN NULL THEN NULL 
		ELSE DATEDIFF(IFNULL(cpy.payment_date, DATE_FORMAT(NOW(), '%Y-%m-%d')), cid.payment_due_date) 
		END Due_In_Days
	FROM
		(
			SELECT
				contract_invoice_detail.*, contract_cost.contractresource_id,contract_invoice.update_time,contract_invoice.payment_due_date,
				CASE WHEN contract_cost.cost_type=288 THEN (
					CASE
					WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
					WHEN contract_cost.payment_role=191 THEN contract_cost.amount
					END
				) END AS 'fd_amount',
				CASE WHEN contract_cost.cost_type IN (251,290) THEN (
					CASE
					WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
					WHEN contract_cost.payment_role=191 THEN contract_cost.amount
					END
				) END AS 'laytime_amount'
			FROM
				contract_invoice_detail
			LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
			LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
			WHERE (			contract_invoice.invoice_status_id = 64
		OR contract_invoice.invoice_status_id = 62
		OR contract_invoice.invoice_status_id = 63
		OR contract_invoice.invoice_status_id = 61
		OR contract_invoice.invoice_status_id = 152
		OR contract_invoice.invoice_status_id = 153
		OR contract_invoice.invoice_status_id = 154) 
			ORDER BY
				contract_invoice.update_time DESC
		) cid
	LEFT JOIN (
		SELECT
			contractresource.id,
			contractall.role_id,
			contractresource.resource_ref AS 'Res_No.',
			contractall.contract_id AS 'Crt_No.',
			commodity.cn_name AS 'Commodity_CN',
			commodity.short_name AS 'Commodity',
			contractall.ship_name AS 'Vesl',
			bls.issue_date AS 'BL_Date',
			bls.issue_weight AS 'BL_Qty',
			contractall.counterparty_name AS 'Crt_Party',
			contractall.Regard_As AS 'Regard_As',
			contractresource.price_short_form AS 'Price',
			contractall.trader_id,
			contractall.profit_center_id,
			contractall.cost_center
		FROM
			contractresource
		LEFT JOIN (
			SELECT
				contract.id,
				contract.trader_id,
				contract.profit_center_id,
				contract.cost_center,
				contract.contract_id,
				contract.role_id,
				company.company_name AS 'counterparty_name',
				regardCompany.company_name AS 'Regard_As',
				shipcse.ship_name AS 'ship_name'
			FROM
				contract
			LEFT JOIN company ON company.id = contract.counterparty_id
			LEFT JOIN company regardCompany ON regardCompany.id = contract.regard_counterparty_id
			LEFT JOIN (
				SELECT DISTINCT
					(
						contract_shipment_event.contract_id
					),
					ship.`name` AS 'ship_name'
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
	) cr ON cr.id = cid.contractresource_id
	LEFT JOIN (
		SELECT
			contract_invoice.id,
			contract_invoice.update_time,
			contract_invoice.invoice_type_id,
			contract_invoice.invoice_status_id,
			contract_invoice.invoice_ref,
			contract_invoice.payment_role,
			contract_invoice.create_date,
			contract_invoice.supplier_invoice_number,
			ti.description AS 'tid',
			si.description AS 'sid',
			cpd.Payment_Mode,
			company.company_name AS 'Invoice_Party',
			cpd.amount AS 'Settled_Value',
			cpd.Settled_Date AS 'Settled_Date',
			contract_invoice.amount,
			CASE
		WHEN cpd.amount IS NULL THEN
			contract_invoice.amount
		ELSE
			contract_invoice.amount - cpd.amount
		END AS 'Outstanding'
		FROM
			contract_invoice
		LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
		LEFT JOIN item si ON si.id = contract_invoice.invoice_status_id
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				SUM(
					contract_payment_detail.amount
				) AS 'amount',
				contract_payment_detail.contract_invoice_id,
				GROUP_CONCAT(
					DISTINCT (
						contract_payment.payment_date
					) SEPARATOR '/'
				) AS 'Settled_Date',
			item.`name` 'Payment_Mode'
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			LEFT JOIN item ON contract_payment.payment_term = item.id
			WHERE
				contract_payment.payment_status = 38
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) cpd ON cpd.contract_invoice_id = contract_invoice.id
		WHERE
			contract_invoice.invoice_status_id = 64
		OR contract_invoice.invoice_status_id = 62
		OR contract_invoice.invoice_status_id = 63
		OR contract_invoice.invoice_status_id = 61
		OR contract_invoice.invoice_status_id = 152
		OR contract_invoice.invoice_status_id = 153
		OR contract_invoice.invoice_status_id = 154
	) ci ON ci.id = cid.invoice_id
	LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
	LEFT JOIN (
		SELECT ci.`id`, MAX(cp.`payment_date`) payment_date
		FROM `contract_invoice` ci
		LEFT OUTER JOIN `contract_payment_detail` cpd ON cpd.`contract_invoice_id` = ci.`id`
		LEFT OUTER JOIN `contract_payment` cp ON cp.`id` = cpd.`payment_id`
		GROUP BY ci.`id`
	) cpy ON cpy.id = cid.invoice_id
	WHERE
	 cr.role_id = 1
	AND ci.invoice_ref IS NOT NULL
	GROUP BY
		cid.cost_id
	ORDER BY
		cid.update_time DESC
	) t
