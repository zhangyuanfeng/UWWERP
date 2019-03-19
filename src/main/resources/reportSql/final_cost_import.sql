SELECT *
FROM 
(SELECT distinct 
'1' AS 'Role',
ROUND(IFNULL(final.amount,0) + IFNULL(pa.amount,0) + pro.amount,2) AS 'Total',
updateTime.update_time AS 'Latest_Time',
contractall.contract_id AS 'Crt_No.',
 contractresource.resource_ref AS 'Res_No.',
 contractall.counterparty_name AS 'Crt_Party',
 commodity.short_name AS 'Commodity',
 shipcse.ship_name AS 'Vesl',
 ROUND(pro.costAmount,2) AS 'pro_Inv',
 ROUND(pro.amount,2)  AS 'pro_Bal',
 ROUND(pa.costAmount,2)  AS 'pa_Inv',
 ROUND(pa.amount,2)  AS 'pa_Bal',
 pa.lccover AS 'pa_LC',
 pa.realpayment AS 'pa_REAL',
 ROUND(final.costAmount,2)  AS 'final_Inv',
 ROUND(final.amount,2)  AS 'final_Bal',
 final.lccover AS 'final_LC',
 final.realpayment AS 'final_REAL',
 ROUND(fd.amount,2) AS 'fd_Inv',
 fd.`status` AS 'fd_Inv_Status',
 ROUND(laytime.amount,2) AS 'laytime_Inv',
 laytime.`status` AS 'laytime_Inv_Status',
 ROUND(other.amount,2) AS 'OTHERCOST',
 other.`status` AS 'other_Inv_Status',
CASE WHEN invoiceDMT.DMT IS NOT NULL AND final.amount IS NOT NULL  THEN
	ROUND(ROUND(final.amount + IFNULL(pa.amount,0) + pro.amount,2)/invoiceDMT.DMT,4)
ELSE CASE WHEN  actual.DMT IS NOT NULL AND final.amount IS NOT NULL THEN
ROUND(ROUND(final.amount + IFNULL(pa.amount,0) + pro.amount,2)/actual.DMT,4)
ELSE '' END
END AS 'fianl_unit'
FROM
	contractresource 
LEFT JOIN (select contract_cost.contractresource_id,MAX(contract_invoice.update_time) as update_time  from contract_invoice 
LEFT JOIN contract_invoice_detail on contract_invoice.id = contract_invoice_detail.invoice_id
LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id
GROUP BY contract_cost.contractresource_id) updateTime on updateTime.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount',
		SUM(pro2.costAmount) AS 'costAmount', 
		GROUP_CONCAT(pro2.`status` SEPARATOR '\\') AS 'status',
		pro2.update_time,
		pro2.counterparty,
		pro2.contract_id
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
			contract_cost.contract_id,
			contract_cost.amount AS 'costAmount'
		FROM
			contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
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
			invoice_type_id = 141 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 29
			GROUP BY contract_invoice.id
		) pro2
	GROUP BY
		pro2.contractresource_id
	ORDER BY
		pro2.contractresource_id
) pro ON pro.contractresource_id = contractresource.id /*二次发票*/
LEFT JOIN (
	SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount',
		SUM(pa2.paymentamount) AS 'paymentAmount',
		GROUP_CONCAT(pa2.`status` SEPARATOR '\\') AS 'status',
		pa2.update_time,
		pa2.counterparty,
		pa2.contract_id,
		SUM(pa2.costAmount) AS 'costAmount',
		CASE WHEN pa2.settlement_times IN (282,332) THEN 'LC' ELSE 'TT' END 'lccover',GROUP_CONCAT(pa2.payment_term SEPARATOR '\\') 'realpayment'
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
			contract_cost.contract_id,
			contract_cost.amount AS 'costAmount',letterofcredit.settlement_times,pa1.payment_term
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty',payment.payment_term
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,GROUP_CONCAT(item.`name` SEPARATOR '\\') payment_term,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			LEFT JOIN item ON item.id = contract_payment.payment_term
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN lc_resource_mapping ON lc_resource_mapping.resource_id = contract_cost.contractresource_id 
		LEFT JOIN letterofcredit ON letterofcredit.id = lc_resource_mapping.lc_id 
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 142
			GROUP BY contract_invoice.id
		) pa2
	GROUP BY
		pa2.contractresource_id
	ORDER BY
		pa2.contractresource_id
) pa ON pa.contractresource_id = contractresource.id /*尾款发票*/
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount',
		SUM(final2.cost_amount) AS 'costAmount',
		GROUP_CONCAT(
			final2.`status` SEPARATOR '\\'
		) AS 'status',
		final2.update_time,
		final2.counterparty,
		final2.contract_id,
		CASE WHEN final2.settlement_times IN (283,332) THEN 'LC' ELSE 'TT' END AS 'lccover',GROUP_CONCAT(final2.payment_term SEPARATOR '\\') 'realpayment'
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
			contract_cost.contract_id,
			contract_cost.amount AS 'cost_amount',final1.payment_term,letterofcredit.settlement_times
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty',payment.payment_term
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,GROUP_CONCAT(item.`name` SEPARATOR '\\') payment_term,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			LEFT JOIN item ON item.id = contract_payment.payment_term
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN lc_resource_mapping ON lc_resource_mapping.resource_id = contract_cost.contractresource_id
		LEFT JOIN letterofcredit ON letterofcredit.id = lc_resource_mapping.lc_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 144
			GROUP BY contract_invoice.id
		) final2
	GROUP BY
		final2.contractresource_id
	ORDER BY
		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id /*FreightDiff*/
LEFT JOIN (
	SELECT
		fd2.contractresource_id,
		SUM(fd2.amount) AS 'amount',
		SUM(fd2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(fd2.invoiceamount) >= ABS(IFNULL(fd2.paymentamount,0)) THEN fd2.paymentamount
		ELSE fd2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			fd2.`status` SEPARATOR '\\'
		) AS 'status',
		fd2.update_time,
		fd2.counterparty,
		fd2.contract_id
	FROM
		(
		SELECT
			contract_cost.contractresource_id,
			CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
			ELSE contract_cost.amount END AS 'amount',
			CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
			ELSE contract_cost.amount END END AS 'invoiceamount',
			CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-fd1.paymentAmount
			ELSE fd1.paymentAmount END END AS 'paymentamount',
			CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
			ELSE
				fd1.`status`
			END AS 'status',
			fd1.update_time,
			fd1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type = 288)	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_status_id,
				contract_invoice.invoice_type_id,
				contract_invoice.update_time,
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
				WHERE contract_invoice.invoice_status_id NOT IN (67)
		) fd1 ON fd1.id = contract_invoice_detail.invoice_id
	) fd2
	GROUP BY
		fd2.contractresource_id
	ORDER BY
		fd2.contractresource_id
) fd ON fd.contractresource_id = contractresource.id /*LAYTIME*/
LEFT JOIN (
	SELECT
		laytime2.contractresource_id,
		SUM(laytime2.amount) AS 'amount',
		SUM(laytime2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(laytime2.invoiceamount) >= ABS(IFNULL(laytime2.paymentamount,0)) THEN laytime2.paymentamount
		ELSE laytime2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			laytime2.`status` SEPARATOR '\\'
		) AS 'status',
		laytime2.update_time,
		laytime2.counterparty,
		laytime2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END AS 'amount',
				CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
				CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-laytime1.paymentAmount
				ELSE laytime1.paymentAmount END END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
			ELSE
				laytime1.`status`
			END AS 'status',
			laytime1.update_time,
			laytime1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type IN (251, 290) )	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_type_id,
				contract_invoice.invoice_status_id,
				contract_invoice.update_time,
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
		WHERE contract_invoice.invoice_status_id NOT IN (67)
		) laytime1 ON laytime1.id = contract_invoice_detail.invoice_id
		) laytime2
	GROUP BY
		laytime2.contractresource_id
	ORDER BY
		laytime2.contractresource_id
) laytime ON laytime.contractresource_id = contractresource.id
/*OTHER*/
LEFT JOIN (
	SELECT
		other2.contractresource_id,
		SUM(other2.amount) AS 'amount',
		SUM(other2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(other2.invoiceamount) >= ABS(IFNULL(other2.paymentamount,0)) THEN other2.paymentamount
		ELSE other2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			other2.`status` SEPARATOR '\\'
		) AS 'status',
		other2.update_time,
		other2.counterparty,
		other2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END AS 'amount',
				CASE WHEN other1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
			CASE WHEN other1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=192 THEN 0-other1.paymentAmount
			ELSE other1.paymentAmount END END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					IFNULL(other1.`status`,'未出票')
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					IFNULL(other1.`status`,'未出票')
				)
			ELSE
				IFNULL(other1.`status`,'未出票')
			END AS 'status',
			other1.update_time,
			other1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type NOT IN (288,251,290,29,142,144,252,31) )	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.invoice_status_id,
				contract_invoice.invoice_type_id,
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
				WHERE contract_invoice.invoice_status_id NOT IN (67)
		) other1 ON other1.id = contract_invoice_detail.invoice_id
		) other2
	GROUP BY
		other2.contractresource_id
	ORDER BY
		other2.contractresource_id
) other ON other.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.role_id,
		contract.status_id,
		cc.company_name AS 'counterparty_name',
		rc.company_name AS 'Regard_As'
	FROM
		contract
	LEFT JOIN company cc ON cc.id = contract.counterparty_id
	LEFT JOIN company rc ON rc.id = contract.regard_counterparty_id
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contractresource_id
			),
			ship.`name` AS 'ship_name'
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
					GROUP BY contractresource_id
	) AS shipcse ON contractresource.id = shipcse.contractresource_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT rc.contractresource_id, SUM(rc.`value`) AS 'DMT'
	FROM resource_component rc
	WHERE rc.component_id = 145 AND component_value_stage like '%Actual Results%'
	GROUP BY rc.contractresource_id
) actual ON actual.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT contractresource_id, ROUND(SUM(quantity),3) AS 'DMT'
	FROM contract_cost
	WHERE cost_type = 144 AND cost_status != 131
	GROUP BY contractresource_id
) invoiceDMT ON invoiceDMT.contractresource_id = contractresource.id
WHERE
	contractall.role_id = 1
AND contractall.status_id IN (3,4,5,6,14,15,17,18,25) 
AND pro.amount is not null
UNION
SELECT distinct 
'2' AS 'Role',
ROUND(IFNULL(final.amount,0) + IFNULL(pa.amount,0) + pro.amount,2) AS 'Total',
updateTime.update_time AS 'Latest_Time',
contractall.contract_id AS 'Crt_No.',
 ccr.resource_ref AS 'Res_No.',
 contractall.counterparty_name AS 'Crt_Party',
 commodity.short_name AS 'Commodity',
 shipcse.ship_name AS 'Vesl',
 ROUND(pro.costAmount,2) AS 'pro_Inv',
 ROUND(pro.amount,2)  AS 'pro_Bal',
 ROUND(pa.costAmount,2)  AS 'pa_Inv',
 ROUND(pa.amount,2)  AS 'pa_Bal',
 pa.lccover AS 'pa_LC',
 pa.realpayment AS 'pa_REAL',
 ROUND(final.costAmount,2)  AS 'final_Inv',
 ROUND(final.amount,2)  AS 'final_Bal',
 final.lccover AS 'final_LC',
 final.realpayment AS 'final_REAL',
 ROUND(fd.amount,2) AS 'fd_Inv',
 fd.`status` AS 'fd_Inv_Status',
 ROUND(laytime.amount,2) AS 'laytime_Inv',
 laytime.`status` AS 'laytime_Inv_Status',
 ROUND(other.amount,2) AS 'OTHERCOST',
 other.`status` AS 'other_Inv_Status',
CASE WHEN invoiceDMT.DMT IS NOT NULL AND final.amount IS NOT NULL  THEN
	ROUND(ROUND(final.amount + IFNULL(pa.amount,0) + pro.amount,2)/invoiceDMT.DMT,4)
ELSE CASE WHEN  actual.DMT IS NOT NULL AND final.amount IS NOT NULL THEN
ROUND(ROUND(final.amount + IFNULL(pa.amount,0) + pro.amount,2)/actual.DMT,4)
ELSE '' END
END AS 'fianl_unit'
FROM
	contractresource 
LEFT JOIN contractresource ccr on ccr.id = contractresource.counterparty_resource
LEFT JOIN (select contract_cost.contractresource_id,MAX(contract_invoice.update_time) as update_time  from contract_invoice 
LEFT JOIN contract_invoice_detail on contract_invoice.id = contract_invoice_detail.invoice_id
LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id
GROUP BY contract_cost.contractresource_id) updateTime on updateTime.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount',
		SUM(pro2.costAmount) AS 'costAmount', 
		GROUP_CONCAT(pro2.`status` SEPARATOR '\\') AS 'status',
		pro2.update_time,
		pro2.counterparty,
		pro2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=191 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
			CASE WHEN pro1.payment_role=191 THEN 0-pro1.paymentAmount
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
			contract_cost.contract_id,
			contract_cost.amount AS 'costAmount'
		FROM
			contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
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
			invoice_type_id = 141 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 29
			GROUP BY contract_invoice.id
		) pro2
	GROUP BY
		pro2.contractresource_id
	ORDER BY
		pro2.contractresource_id
) pro ON pro.contractresource_id = contractresource.id /*二次发票*/
LEFT JOIN (
SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount',
		SUM(pa2.paymentamount) AS 'paymentAmount',
		GROUP_CONCAT(pa2.`status` SEPARATOR '\\') AS 'status',
		pa2.update_time,
		pa2.counterparty,
		pa2.contract_id,
		SUM(pa2.costAmount) AS 'costAmount',
		CASE WHEN pa2.settlement_times IN (282,332) THEN 'LC' ELSE 'TT' END 'lccover',GROUP_CONCAT(pa2.payment_term SEPARATOR '\\') 'realpayment'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pa1.payment_role=191 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN pa1.payment_role=191 THEN 0-pa1.paymentAmount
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
			contract_cost.contract_id,
			contract_cost.amount AS 'costAmount',letterofcredit.settlement_times,pa1.payment_term
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty',payment.payment_term
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,GROUP_CONCAT(item.`name` SEPARATOR '\\') payment_term,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			LEFT JOIN item ON item.id = contract_payment.payment_term
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN lc_resource_mapping ON lc_resource_mapping.resource_id = contract_cost.contractresource_id
		LEFT JOIN letterofcredit ON letterofcredit.id = lc_resource_mapping.lc_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 142
			AND ( letterofcredit.status_id is NULL OR letterofcredit.status_id <> 123 )
			GROUP BY contract_invoice.id
		) pa2
	GROUP BY
		pa2.contractresource_id
	ORDER BY
		pa2.contractresource_id
) pa ON pa.contractresource_id = contractresource.id /*尾款发票*/
LEFT JOIN (
SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount',
		SUM(final2.cost_amount) AS 'costAmount',
		GROUP_CONCAT(
			final2.`status` SEPARATOR '\\'
		) AS 'status',
		final2.update_time,
		final2.counterparty,
		final2.contract_id,
		CASE WHEN final2.settlement_times IN (283,332) THEN 'LC' ELSE 'TT' END AS 'lccover',GROUP_CONCAT(final2.payment_term SEPARATOR '\\') 'realpayment'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=191 THEN 0-contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN final1.payment_role=191 THEN 0-final1.paymentAmount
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
			contract_cost.contract_id,
			contract_cost.amount AS 'cost_amount',final1.payment_term,letterofcredit.settlement_times
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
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
			company.company_name AS 'counterparty',payment.payment_term
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,GROUP_CONCAT(item.`name` SEPARATOR '\\') payment_term,
				SUM(contract_payment_detail.amount) paymentAmount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			LEFT JOIN item ON item.id = contract_payment.payment_term
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN lc_resource_mapping ON lc_resource_mapping.resource_id = contract_cost.contractresource_id
		LEFT JOIN letterofcredit ON letterofcredit.id = lc_resource_mapping.lc_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 144
			AND ( letterofcredit.status_id is NULL OR letterofcredit.status_id <> 123 )
			GROUP BY contract_invoice.id
		) final2
	GROUP BY
		final2.contractresource_id
	ORDER BY
		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id /*FreightDiff*/
LEFT JOIN (
	SELECT
		fd2.contractresource_id,
		SUM(fd2.amount) AS 'amount',
		SUM(fd2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(fd2.invoiceamount) >= ABS(IFNULL(fd2.paymentamount,0)) THEN fd2.paymentamount
		ELSE fd2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			fd2.`status` SEPARATOR '\\'
		) AS 'status',
		fd2.update_time,
		fd2.counterparty,
		fd2.contract_id
	FROM
		(
		SELECT
			contract_cost.contractresource_id,
			CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
			ELSE contract_cost.amount END AS 'amount',
			CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
			ELSE contract_cost.amount END END AS 'invoiceamount',
			CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-fd1.paymentAmount
			ELSE fd1.paymentAmount END END AS 'paymentamount',
			CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
			ELSE
				fd1.`status`
			END AS 'status',
			fd1.update_time,
			fd1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type = 288)	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_status_id,
				contract_invoice.invoice_type_id,
				contract_invoice.update_time,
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
				WHERE contract_invoice.invoice_status_id NOT IN (67)
		) fd1 ON fd1.id = contract_invoice_detail.invoice_id
	) fd2
	GROUP BY
		fd2.contractresource_id
	ORDER BY
		fd2.contractresource_id
) fd ON fd.contractresource_id = contractresource.id /*LAYTIME*/
LEFT JOIN (
	SELECT
		laytime2.contractresource_id,
		SUM(laytime2.amount) AS 'amount',
		SUM(laytime2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(laytime2.invoiceamount) >= ABS(IFNULL(laytime2.paymentamount,0)) THEN laytime2.paymentamount
		ELSE laytime2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			laytime2.`status` SEPARATOR '\\'
		) AS 'status',
		laytime2.update_time,
		laytime2.counterparty,
		laytime2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END AS 'amount',
				CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
				CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-laytime1.paymentAmount
				ELSE laytime1.paymentAmount END END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
			ELSE
				laytime1.`status`
			END AS 'status',
			laytime1.update_time,
			laytime1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type IN (251, 290) )	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_type_id,
				contract_invoice.invoice_status_id,
				contract_invoice.update_time,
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
		WHERE contract_invoice.invoice_status_id NOT IN (67)
		) laytime1 ON laytime1.id = contract_invoice_detail.invoice_id
		) laytime2
	GROUP BY
		laytime2.contractresource_id
	ORDER BY
		laytime2.contractresource_id
) laytime ON laytime.contractresource_id = contractresource.id
/*OTHER*/
LEFT JOIN (
	SELECT
		other2.contractresource_id,
		SUM(other2.amount) AS 'amount',
		SUM(other2.invoiceamount) AS 'invoiceamount',
		SUM(CASE WHEN ABS(other2.invoiceamount) >= ABS(IFNULL(other2.paymentamount,0)) THEN other2.paymentamount
		ELSE other2.invoiceamount END) AS 'paymentamount',
		GROUP_CONCAT(
			other2.`status` SEPARATOR '\\'
		) AS 'status',
		other2.update_time,
		other2.counterparty,
		other2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END AS 'amount',
				CASE WHEN other1.invoice_type_id IN (140,141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
			CASE WHEN other1.invoice_type_id IN (140,141,155,156) THEN 0
			ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-other1.paymentAmount
			ELSE other1.paymentAmount END END AS 'paymentamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					IFNULL(other1.`status`,'未出票')
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					IFNULL(other1.`status`,'未出票')
				)
			ELSE
				IFNULL(other1.`status`,'未出票')
			END AS 'status',
			other1.update_time,
			other1.counterparty,
			contract_cost.contract_id
		FROM
		(select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
		AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id ) AND contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type NOT IN (288,251,290,29,142,144,252,31) )	contract_cost
		LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.invoice_status_id,
				contract_invoice.invoice_type_id,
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
				WHERE contract_invoice.invoice_status_id NOT IN (67)
		) other1 ON other1.id = contract_invoice_detail.invoice_id
		) other2
	GROUP BY
		other2.contractresource_id
	ORDER BY
		other2.contractresource_id
) other ON other.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.role_id,
		contract.status_id,
		cc.company_name AS 'counterparty_name',
		rc.company_name AS 'Regard_As'
	FROM
		contract
	LEFT JOIN company cc ON cc.id = contract.counterparty_id
	LEFT JOIN company rc ON rc.id = contract.regard_counterparty_id
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contractresource_id
			),
			ship.`name` AS 'ship_name'
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
					GROUP BY contractresource_id
	) AS shipcse ON contractresource.id = shipcse.contractresource_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT rc.contractresource_id, SUM(rc.`value`) AS 'DMT'
	FROM resource_component rc
	WHERE rc.component_id = 145 AND component_value_stage like '%Actual Results%'
	GROUP BY rc.contractresource_id
) actual ON actual.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT contractresource_id, ROUND(SUM(quantity),3) AS 'DMT'
	FROM contract_cost
	WHERE cost_type = 144 AND cost_status != 131
	GROUP BY contractresource_id
) invoiceDMT ON invoiceDMT.contractresource_id = contractresource.id
WHERE
	contractall.role_id = 2
AND contractall.status_id IN (3,4,5,6,14,15,17,18,25) 
AND pro.amount is not null) DATAS
ORDER BY DATAS.`Res_No.`,DATAS.Role