SELECT
	contractall.contract_id AS 'Crt_No.',
	contractresource.resource_ref AS 'Res_No.',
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
 crf.pricecenter_pro AS 'Pro_Price',
 CASE
WHEN crf.pricecenter_final = 0
OR crf.pricecenter_final IS NULL THEN
	crf.pricecenter_mtd
END AS 'MTD_Price',
 crf.pricecenter_final AS 'Final_Price',
 IFNULL(settled_ar.amount, 0) - IFNULL(settled_ap.amount, 0) AS 'Settled_Value',
 (
	(
		CASE
		WHEN crf.pricecenter_final > 10 THEN
			crf.pricecenter_final
		WHEN crf.pricecenter_mtd > 10 THEN
			crf.pricecenter_mtd
		ELSE
			crf.pricecenter_pro
		END
	) * (
		bls.issue_weight * (1 - h2o.h2o / 100)
	) - (
		IFNULL(settled_ar.amount, 0) - IFNULL(settled_ap.amount, 0)
	)
) AS 'Est_Outstanding',
 crf.final_unit_price 'Est_Price',
 crf.out_lc_amount 'LC_OutSide_Amount',
 crf.qp_start_time,
 crf.qp_end_time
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
	/*妫ｆ牗顑欓崣鎴犮偍*/
	SELECT
		pro.contractresource_id,
		pro.Invoice_Party
	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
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
					contract_invoice.invoice_status_id,
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 141
			AND ci.invoice_status_id IN (63, 64, 152, 153)
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) pro
	GROUP BY
		pro.contractresource_id
) pro ON pro.contractresource_id = contractresource.id
LEFT JOIN (
	/*娴滃本顐奸崣鎴犮偍*/
	SELECT
		adj.contractresource_id,
		adj.Invoice_Party
	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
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
					contract_invoice.invoice_status_id,
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 155
			AND ci.invoice_status_id IN (63, 64, 152, 153)
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) adj
	GROUP BY
		adj.contractresource_id
) adj ON adj.contractresource_id = contractresource.id
LEFT JOIN (
	/*鐏忕偓顑欓崣鎴犮偍*/
	SELECT
		final.contractresource_id,
		final.Invoice_Party
	FROM
		(
			SELECT
				cid.cost_id,
				cc.contractresource_id,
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
					contract_invoice.invoice_status_id,
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					ti.description AS 'tid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.invoice_id
			LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
			WHERE
				ci.invoice_type_id = 156
			AND ci.invoice_status_id IN (63, 64, 152, 153)
			GROUP BY
				cid.cost_id
			ORDER BY
				cid.update_time DESC
		) final
	GROUP BY
		final.contractresource_id
) final ON final.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contractresource_id,
		sum(
			contract_payment_detail.amount
		) AS amount
	FROM
		contract_payment_detail
	LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
	LEFT JOIN (
		SELECT DISTINCT
			contract_cost.contractresource_id,
			contract_invoice_detail.invoice_id
		FROM
			contract_invoice_detail
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
	) invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id
	WHERE
		contract_payment.payment_status = 38
	AND contract_payment.payment_role_id = 191
	GROUP BY
		invoiceResource.contractresource_id
) settled_ap ON settled_ap.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contractresource_id,
		sum(
			contract_payment_detail.amount
		) AS amount
	FROM
		contract_payment_detail
	LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
	LEFT JOIN (
		SELECT DISTINCT
			contract_cost.contractresource_id,
			contract_invoice_detail.invoice_id
		FROM
			contract_invoice_detail
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
	) invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id
	WHERE
		contract_payment.payment_status = 38
	AND contract_payment.payment_role_id = 192
	GROUP BY
		invoiceResource.contractresource_id
) settled_ar ON settled_ar.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.id,
		contractresource.resource_ref
	FROM
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
) cr_ref ON cr_ref.id = contractresource.id
WHERE
	contractall.role_id = 1