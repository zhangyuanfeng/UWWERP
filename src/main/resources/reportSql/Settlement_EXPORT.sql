SELECT
	contractall.contract_id AS 'Crt_No.',
	contractresource.resource_ref AS 'Res_No.',
	cr_ref.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
	CASE
WHEN pro.Invoice_Party IS NOT NULL THEN
	pro.Invoice_Party
ELSE
	CASE
WHEN adj.Invoice_Party IS NOT NULL THEN
	adj.Invoice_Party
ELSE
	final.Invoice_Party
END
END AS 'Invoice_Party',
 commodity.cn_name AS 'Commodity_CN',
 commodity.short_name AS 'Commodity',
 contractall.ship_name AS 'Vesl',
 bls.issue_date AS 'BL_Date',
 bls.issue_weight AS 'BL_Qty',
 CASE
WHEN h2o.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - h2o.h2o / 100)
ELSE
	bls.issue_weight
END AS 'Qty(DMT)',
 contractresource.price_short_form AS 'Price',
 outstanding.Outstanding AS 'Outstanding',
 pro.Pro_Value AS 'Pro_Value',
 pro.Pro_Value_Status AS 'Pro_Value_Status',
 adj.Adj_Value AS 'Adj_Value',
 adj.Adj_Value_Status AS 'Adj_Value_Status',
 final.Final_Value AS 'Final_Value',
 final.Final_Value_Status AS 'Final_Value_Status',
 cost_invoice.Cost_Invoice AS 'Cost_Invoice',
 uninvoiced_cost.Uninvoiced_Cost AS 'Uninvoiced_Cost',
 uninvoiced_cost.Cost_Item AS 'Cost_Item'
 crf.pricecenter_pro AS 'Pro_Price',
 CASE
WHEN crf.pricecenter_final = 0
OR crf.pricecenter_final IS NULL THEN
	crf.pricecenter_mtd
END AS 'MTD_Price',
 crf.pricecenter_final AS 'Final_Price',
 settled.amount AS 'Settled_Value',
 (
	IFNULL(crf.pricecenter_mtd, 0) + IFNULL(crf.pricecenter_final, 0) - IFNULL(settled.amount, 0)
) AS 'Est_Outstanding'























































FROM
	contractresource
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.role_id,
		company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company ON company.id = contract.counterparty_id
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
) bls ON bls.resource_id = contractresource.id /*H2O*/
LEFT JOIN (
	SELECT
		t.contractresource_id,
		t.`value` AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`,
				rch.update_date
			FROM
				resource_component rc
			INNER JOIN resource_component_history rch ON rc.id = rch.resource_component_id
			WHERE
				rc.component_id = 9
			ORDER BY
				rch.update_date DESC
		) t
	GROUP BY
		t.contractresource_id
) h2o ON h2o.contractresource_id = contractresource.id
LEFT JOIN (
	/*首款发票*/
	SELECT
		pro.contractresource_id,
		SUM(pro.Pro_Value) AS 'Pro_Value',
		pro.Pro_Value_Status,
		pro.Invoice_Party
		pro.Invoice_Party




	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
				SUM(cid.amount) AS 'Pro_Value',
				ci.sid AS 'Pro_Value_Status',
				ci.Invoice_Party
				ci.Invoice_Party















			FROM
				(
					SELECT
						contract_invoice_detail.*, contract_invoice.update_time
					FROM
						contract_invoice_detail
					LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
					ORDER BY
						contract_invoice.update_time DESC
				) cid
			LEFT JOIN (
				SELECT
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					si.description AS 'sid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN item si ON si.id = contract_invoice.invoice_status_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 141
			AND cc.cost_status = 129
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) pro
	GROUP BY
		pro.contractresource_id
) pro ON pro.contractresource_id = contractresource.id
LEFT JOIN (
	/*二次发票*/
	SELECT
		adj.contractresource_id,
		SUM(adj.Adj_Value) AS 'Adj_Value',
		adj.Adj_Value_Status,




		adj.Invoice_Party
	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
				SUM(cid.amount) AS 'Adj_Value',
				ci.sid AS 'Adj_Value_Status',
				ci.Invoice_Party
				ci.Invoice_Party















			FROM
				(
					SELECT
						contract_invoice_detail.*, contract_invoice.update_time
					FROM
						contract_invoice_detail
					LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
					ORDER BY
						contract_invoice.update_time DESC
				) cid
			LEFT JOIN (
				SELECT
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					si.description AS 'sid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN item si ON si.id = contract_invoice.invoice_status_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 155
			AND cc.cost_status = 129
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) adj
	GROUP BY
		adj.contractresource_id
) adj ON adj.contractresource_id = contractresource.id
LEFT JOIN (
	/*尾款发票*/
	SELECT
		final.contractresource_id,
		SUM(final.Final_Value) AS 'Final_Value',
		final.Final_Value_Status,




		final.Invoice_Party
	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
				SUM(cid.amount) AS 'Final_Value',
				ci.sid AS 'Final_Value_Status',
				ci.Invoice_Party
				ci.Invoice_Party















			FROM
				(
					SELECT
						contract_invoice_detail.*, contract_invoice.update_time
					FROM
						contract_invoice_detail
					LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
					ORDER BY
						contract_invoice.update_time DESC
				) cid
			LEFT JOIN (
				SELECT
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					si.description AS 'sid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN item si ON si.id = contract_invoice.invoice_status_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 156
			AND cc.cost_status = 129
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) final
	GROUP BY
		final.contractresource_id
) final ON final.contractresource_id = contractresource.id
LEFT JOIN (
	/*未结算发票金额*/
	SELECT
		cc.contractresource_id,
		SUM(cost_payment.amount) AS 'Outstanding'
		contract_cost.contractresource_id,
		cpd.amount
	FROM
		contract_cost cc
		contract_invoice_detail
	LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
	LEFT JOIN (
		SELECT
			cid.cost_id,
			cid.invoice_id,
			cc.contractresource_id,
			SUM(cid.amount) - cpd.amount AS 'amount'
			contract_payment_detail.amount,
			contract_payment_detail.contract_invoice_id
		FROM
			contract_invoice_detail cid
		LEFT JOIN (
			SELECT
				contract_payment_detail.amount,
				contract_payment_detail.contract_invoice_id
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status = 38
		) cpd ON cpd.contract_invoice_id = cid.invoice_id
		LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
		LEFT JOIN contract_invoice ci ON ci.id = cid.invoice_id
			contract_payment_detail
		LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
		WHERE
			cc.cost_status = 129
		GROUP BY
			cid.invoice_id
	) cost_payment ON cost_payment.cost_id = cc.id
	GROUP BY
		cc.contractresource_id
) outstanding ON outstanding.contractresource_id = contractresource.id
LEFT JOIN (
	/*其他发票与状态*/
	SELECT
		cc.contractresource_id,
		GROUP_CONCAT(
			DISTINCT (
				CONCAT(cid.tid, '(', cid.sid, ')')
			) SEPARATOR '/'
		) AS 'Cost_Invoice'
	FROM
		contract_cost cc
	LEFT JOIN (
		SELECT
			cid.cost_id,
			ci.invoice_id,
			ci.invoice_type_id,
			ci.tid,
			ci.sid
		FROM
			(
				SELECT
					contract_invoice_detail.*, contract_invoice.update_time
				FROM
					contract_invoice_detail
				LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
				ORDER BY
					contract_invoice.update_time DESC
			) cid
		LEFT JOIN (
			SELECT
				ci.id AS 'invoice_id',
				ci.invoice_type_id,
				ti.description AS 'tid',
				si.description AS 'sid'
			FROM
				contract_invoice ci
			LEFT JOIN item ti ON ti.id = ci.invoice_type_id
			LEFT JOIN item si ON si.id = ci.invoice_status_id
		) ci ON ci.invoice_id = cid.invoice_id
		LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
		WHERE
			cc.cost_status = 129
		GROUP BY
			cid.cost_id
		ORDER BY
			cid.update_time DESC
	) cid ON cid.cost_id = cc.id
			contract_payment.payment_status = 38
	) cpd ON cpd.contract_invoice_id = contract_invoice_detail.invoice_id
	WHERE
		cc.cost_status = 129
	AND cid.invoice_id IS NOT NULL
	AND cid.invoice_type_id NOT IN (141, 155, 156)
		cpd.amount IS NOT NULL
	AND contract_cost.cost_status = 129
	GROUP BY
		cc.contractresource_id
) cost_invoice ON cost_invoice.contractresource_id = contractresource.id
		invoice_id
	ORDER BY
		contract_cost.contractresource_id
) settled ON settled.contractresource_id = contractresource.id
LEFT JOIN (
	/*未出票COST类别*/





























































	SELECT
		GROUP_CONCAT(
			DISTINCT (ti.description) SEPARATOR '/'
		) AS 'Cost_Item',
		SUM(cc.amount) AS 'Uninvoiced_Cost',
		cc.contractresource_id
		cr.id,
		contractresource.resource_ref
	FROM
		contract_cost cc
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			contract_invoice_detail.invoice_id,
			contract_invoice.update_time
		FROM
			contract_invoice_detail
		LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
		GROUP BY
			contract_invoice_detail.cost_id
		ORDER BY
			contract_invoice.update_time DESC
	) cid ON cid.cost_id = cc.id
	LEFT JOIN contract_invoice ci ON ci.id = cid.invoice_id
	LEFT JOIN item ti ON ti.id = cc.cost_type
	WHERE
		cc.cost_status = 129
	AND cid.invoice_id IS NULL
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cid.update_time DESC
) uninvoiced_cost ON uninvoiced_cost.contractresource_id = contractresource.id
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
) cr_ref ON cr_ref.id = contractresource.id
WHERE
	contractall.role_id = 2