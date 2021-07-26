SELECT DISTINCT
	contractall.contract_id AS 'Crt_No.',
	contractall.Crt_Type,
	cr_ref.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
	contractall.regardAs AS 'RegardAs',
	contractall.Profit_Center AS 'Profit_Center',
	lc_amount.lc_up_amount AS 'MAX_LC',lc_amount.actual_lc_expiry_date AS 'LC_Expired',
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
 contractresource.ship AS 'Vesl',
 bls.issue_date AS 'BL_Date',
 IFNULL(bls.issue_weight,contractresource.quantity) AS 'BL_Qty',
 CASE
WHEN h2o.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	ROUND(bls.issue_weight * (1 - h2o.h2o / 100),3)
ELSE  CASE
WHEN h2oL.h2o IS NOT NULL THEN
	ROUND(IFNULL(bls.issue_weight,contractresource.quantity) * (1 - h2oL.h2o / 100),3)
END END AS 'Qty(DMT)',
 contractresource.price_short_form AS 'Price',
 crf.pricecenter_pro AS 'Pro_Price',
 CASE WHEN crf.pricecenter_mtd IS NOT NULL AND crf.pricecenter_mtd > 10  THEN
	crf.pricecenter_mtd ELSE crf.current_mtd 
END AS 'MTD_Price',
 crf.pricecenter_final AS 'Final_Price',
 ROUND(settled.amount,2) AS 'Settled_Value',
 ROUND((
	(
		CASE
		WHEN crf.pricecenter_final > 10 THEN
			crf.pricecenter_final
		WHEN crf.pricecenter_mtd > 10 THEN
			crf.pricecenter_mtd
		ELSE
			crf.final_unit_price
		END
	) * (
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oL.h2o) / 100)
	) - IFNULL(settled.amount, 0)
),2) AS 'Est_Outstanding',
	CASE WHEN crf.pricecenter_pro > 10 THEN
  ROUND((
	(
		CASE WHEN crf.pricecenter_mtd > 10 THEN
			crf.pricecenter_mtd
		ELSE
			crf.final_unit_price
		END
	) * (
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oL.h2o)/ 100)
	) - (IFNULL(pro.amount,crf.pricecenter_pro*IFNULL(bls.issue_weight,contractresource.quantity)*(1 - IFNULL(h2o.h2o,h2oL.h2o) / 100)))
),2) ELSE null end AS 'Est_PA',pro.amount 'PA_IV',
 crf.final_unit_price 'Est_Price',
 CASE WHEN lc_amount.lc_up_amount is not null THEN
 GREATEST(ROUND(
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
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oL.h2o) / 100)
	) - lc_amount.lc_up_amount,2),0)
ELSE NULL END AS 'LC_OutSide_Amount',
 crf.qp_start_time,
 crf.qp_end_time,nor.nor_date,
 crf.qp_start_time,
 crf.qp_end_time,nor.nor_date,
CASE WHEN final.Invoice_Party is not null THEN 'Final' ELSE
CASE WHEN adj.Invoice_Party is not null THEN 'Price Adj' ELSE
CASE WHEN pro.Invoice_Party is not null THEN 'Prov' ELSE
'' END END END AS 'Inovice'
FROM
	contractresource
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.status_id,
		contract.role_id,
		company_team.team_name AS 'Profit_Center',
		company.company_name AS 'counterparty_name',
		regardCompany.company_name AS 'regardAs',
		item.`name` AS 'Crt_Type'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN company AS regardCompany ON regardCompany.id = contract.regard_counterparty_id
	LEFT JOIN item on item.id = contract.contract_type_id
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
LEFT JOIN (SELECT resource_id, SUM(lc_up) AS lc_up_amount,actual_lc_expiry_date from
(select CASE WHEN letterofcredit.settlement_times = 281 THEN 0 ELSE ROUND(lc_resource_mapping.amount*(100+positive_tolerance)/100,2) END AS lc_up,lc_resource_mapping.resource_id, actual_lc_expiry_date from letterofcredit
LEFT JOIN lc_resource_mapping on lc_resource_mapping.lc_id = letterofcredit.id
WHERE letterofcredit.status_id IN (121,122,148,150,254,378)) lc GROUP BY resource_id) lc_amount ON lc_amount.resource_id = contractresource.id 
LEFT JOIN (
	SELECT
		t.contractresource_id,
		AVG(t.`value`) AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like '%|Load|%')
		) t
	GROUP BY
		t.contractresource_id
) h2o ON h2o.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		t.contractresource_id,
		AVG(t.`value`) AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like 'Contract Value')
		) t
	GROUP BY
		t.contractresource_id
) h2oL ON h2oL.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		pro.contractresource_id,
		pro.Invoice_Party, pro.amount
	FROM
		(
			SELECT
				cid.contractresource_id,
				ci.Invoice_Party,
				SUM(ci.amount) AS amount
			FROM
				(
					SELECT
						DISTINCT ci.id,cc.contractresource_id
					FROM
						contract_invoice_detail
					LEFT JOIN contract_invoice ci ON ci.id = contract_invoice_detail.invoice_id
					LEFT JOIN contract_cost cc ON cc.id = contract_invoice_detail.cost_id
				) cid
			LEFT JOIN (
				SELECT
					contract_invoice.invoice_status_id,
					contract_invoice.id,
					contract_invoice.update_time,
					contract_invoice.invoice_type_id,
					contract_invoice.amount,
					ti.description AS 'tid',
					company.company_code AS 'Invoice_Party'
				FROM
					contract_invoice
				LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
				LEFT JOIN company ON company.id = contract_invoice.counterparty_id
			) ci ON ci.id = cid.id
			WHERE
				ci.invoice_type_id IN (141,674) 
			AND ci.invoice_status_id IN (63, 64, 152, 153)
			GROUP BY
				cid.contractresource_id
		) pro
	GROUP BY
		pro.contractresource_id
) pro ON pro.contractresource_id = contractresource.id
LEFT JOIN (
	/*二次发票*/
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
	/*尾款发票*/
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
			CASE
			WHEN invoiceResource.payment_role = 191 THEN
				0 - IFNULL(
					contract_payment_detail.amount,
					0
				)
			ELSE
				contract_payment_detail.amount
			END
		) AS amount
	FROM
		contract_payment_detail
	LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
	LEFT JOIN (
		SELECT DISTINCT
			contract_cost.contractresource_id,
			contract_invoice.payment_role,
			contract_invoice_detail.invoice_id
		FROM
			contract_invoice_detail
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract c ON c.id = contract_invoice.contract_id
		WHERE (contract_invoice.counterparty_id = c.counterparty_id OR contract_invoice.counterparty_id = c.invoice_counterparty_id )
			AND contract_invoice.invoice_type_id in (140,141,155,156)
	) invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id
	WHERE
		contract_payment.payment_status = 38
	GROUP BY
		invoiceResource.contractresource_id
) settled ON settled.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.id,
		contractresource.resource_ref
	FROM
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
) cr_ref ON cr_ref.id = contractresource.id
LEFT JOIN (
select contractresource_id,event_time AS nor_date from contract_shipment_event 
where event_id = 224 and subevent_type = 211 GROUP BY contractresource_id
) nor ON nor.contractresource_id = contractresource.id
WHERE
	contractall.role_id = 2 AND contractall.status_id != 8 AND contractall.status_id != 24 AND contractall.status_id != 25 AND contractall.status_id != 11