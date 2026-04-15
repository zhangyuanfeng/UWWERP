SELECT DISTINCT 
	contractall.contract_id AS 'Crt_No.',
	contractall.Crt_Type,
	contractresource.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
	contractall.regardAs AS 'RegardAs',
	contractall.Profit_Center AS 'Profit_Center',
	lc_amount.lc_up_amount AS 'MAX_LC',lc_amount.actual_lc_expiry_date AS 'LC_Expired',
	CASE
WHEN pro.counterparty IS NOT NULL THEN
	pro.counterparty
ELSE
	CASE
WHEN pa.counterparty IS NOT NULL THEN
	pa.counterparty
ELSE
	final.counterparty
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
WHEN h2oc.h2o IS NOT NULL THEN
	ROUND(IFNULL(bls.issue_weight,contractresource.quantity) * (1 - h2oc.h2o / 100),3)
END END AS 'Qty(DMT)',
h2o.h2o AS 'H2O',fe.h2o AS 'Fe',
 contractresource.price_short_form AS 'Price',
 crf.pricecenter_pro AS 'Pro_Price',
 CASE WHEN crf.pricecenter_mtd IS NOT NULL AND crf.pricecenter_mtd > 10 THEN
	crf.pricecenter_mtd ELSE crf.final_unit_price 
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
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oc.h2o) / 100)
	) - (IFNULL(settled.amount, 0))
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
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oc.h2o)/ 100)
	) - (IFNULL(pro.amount,crf.pricecenter_pro*IFNULL(bls.issue_weight,contractresource.quantity)*(1 - IFNULL(h2o.h2o,h2oc.h2o) / 100)))
),2) ELSE null end  - CASE WHEN contractall.regardAs = 'ATLAS' THEN IFNULL(pa.amount,0) ELSE 0 END  AS 'Est_PA',pro.amount 'PA_IV',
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
		IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oc.h2o) / 100)
	) - lc_amount.lc_up_amount,2),0)
ELSE NULL END AS 'LC_OutSide_Amount',
 crf.qp_start_time,
 crf.qp_end_time,nor.nor_date,
CASE WHEN final.counterparty is not null THEN 'Final' ELSE
CASE WHEN pa.counterparty is not null THEN 'Price Adj' ELSE
CASE WHEN pro.counterparty is not null THEN 'Prov' ELSE
'' END END END AS 'Inovice', 
CASE WHEN final.counterparty is not null THEN final.`status` ELSE
CASE WHEN pa.counterparty is not null THEN pa.`status` ELSE
CASE WHEN pro.counterparty is not null THEN pro.`status` ELSE
'' END END END AS 'InoviceStatus',
CASE WHEN final.counterparty is not null THEN ROUND(final.amount,2) ELSE
CASE WHEN pa.counterparty is not null THEN ROUND(pa.amount,2) ELSE
CASE WHEN pro.counterparty is not null THEN ROUND(pro.amount,2) ELSE
'' END END END AS 'InoviceAmount'
FROM
	contractresource
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.role_id,
		contract.status_id,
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
(select CASE WHEN letterofcredit.settlement_times = 281 THEN 0 ELSE ROUND(letterofcredit.lc_amount*(100+positive_tolerance)/100,2) END AS lc_up,lc_resource_mapping.resource_id, actual_lc_expiry_date from letterofcredit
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
) h2oc ON h2oc.contractresource_id = contractresource.id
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
				rc.component_id = 2 AND (rc.component_value_stage like '%|Load|%')
		) t
	GROUP BY
		t.contractresource_id
) fe ON fe.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount',
		SUM(pro2.paymentamount) AS 'paymentAmount',
		GROUP_CONCAT(pro2.`status` SEPARATOR '\\') AS 'status',
		pro2.update_time,
		pro2.counterparty,
		pro2.contract_id,
		pro2.userid
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=192 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN pro1.payment_role=192 THEN 0-pro1.paymentAmount
				ELSE pro1.paymentAmount END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', pro1.`status`)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', pro1.`status`)
			ELSE
				pro1.`status`
			END AS 'status',
			pro1.update_time,
			pro1.counterparty,
			pro1.userid,
			contract_cost.contract_id
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role,
				`user`.userid,
				CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
				IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
				CASE
			WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
				'已结算'
			ELSE
			CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
			ELSE CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END END 
			END AS 'status',
			company.company_name AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN `user` ON contract_invoice.create_by = user.id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id IN (140,141,674) AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL 
			GROUP BY contract_invoice.id
		) pro2
	GROUP BY
		pro2.contractresource_id
	ORDER BY
		pro2.contractresource_id
) pro ON pro.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount',
		SUM(pa2.paymentamount) AS 'paymentAmount',
		GROUP_CONCAT(pa2.`status` SEPARATOR '\\') AS 'status',
		pa2.update_time,
		pa2.counterparty,
		pa2.contract_id,
		pa2.userid
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pa1.payment_role=192 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN pa1.payment_role=192 THEN 0-pa1.paymentAmount
				ELSE pa1.paymentAmount END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', pa1.`status`)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', pa1.`status`)
			ELSE
				pa1.`status`
			END AS 'status',
			pa1.update_time,
			pa1.counterparty,
			pa1.userid,
			contract_cost.contract_id
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role,
				`user`.userid,
				CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
				IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
				CASE
			WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
				'已结算'
			ELSE
			CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
			ELSE CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END END 
			END AS 'status',
			company.company_name AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN `user` ON contract_invoice.create_by = user.id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id IN (155,681) AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL 
			GROUP BY contract_invoice.id
		) pa2
	GROUP BY
		pa2.contractresource_id
	ORDER BY
		pa2.contractresource_id
) pa ON pa.contractresource_id = contractresource.id /*β�Ʊ*/
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount',
		SUM(final2.paymentamount) AS 'paymentAmount',
		GROUP_CONCAT(
			final2.`status` SEPARATOR '\\'
		) AS 'status',
		final2.update_time,
		final2.counterparty,
		final2.contract_id,
		final2.userid,
final2.payment_due_date,GREATEST(final2.pendingDate,0) pendingDate
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=192 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN final1.payment_role=192 THEN 0-final1.paymentAmount
				ELSE final1.paymentAmount END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					final1.`status`
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					final1.`status`
				)
			ELSE
				CONCAT(final1.`status`)
			END AS 'status',
			final1.update_time,
			final1.counterparty,
			final1.userid,
			contract_cost.contract_id,
			MAX(final1.payment_due_date) payment_due_date,paymentDate,
			MAX(final1.pendingDate) pendingDate
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				`user`.userid,
				contract_invoice.payment_role,
				CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
				IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
				CASE
			WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
				'已结算'
			ELSE
			CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
			ELSE CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END END 
			END AS 'status',
			company.company_name AS 'counterparty',
			contract_invoice.payment_due_date,payment.paymentDate, DATEDIFF(IFNULL(payment.paymentDate,CURDATE()),payment_due_date) pendingDate
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN `user` ON `user`.id = contract_invoice.create_by
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				SUM(contract_payment_detail.amount) paymentAmount,
				MAX(contract_payment.payment_date) paymentDate
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL 
			GROUP BY contract_invoice.id
		) final2
	GROUP BY
		final2.contractresource_id
	ORDER BY
		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id 
LEFT JOIN (
	SELECT
		contractresource_id,
		sum(
			CASE
			WHEN invoiceResource.payment_role = 192 THEN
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
			AND contract_invoice.invoice_type_id in (140,141,155,156,674)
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
	contractall.role_id = 1 AND contractall.status_id != 8 AND contractall.status_id != 24 AND contractall.status_id != 25 AND contractall.status_id != 12 