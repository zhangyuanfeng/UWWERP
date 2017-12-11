SELECT distinct 
	contractall.contract_id AS 'Crt_No.',
	cr.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
	contractall.Regard_As,
	ev.export_inv_warning AS exportInvWarning,
	ev.export_inv_due_date AS exportInvDueDate,
	CASE
WHEN final.counterparty IS NOT NULL THEN
	final.counterparty
ELSE
	CASE
WHEN pa.counterparty IS NOT NULL THEN
	pa.counterparty
WHEN pro.counterparty IS NOT NULL THEN
	pro.counterparty
WHEN fd.counterparty IS NOT NULL THEN
	fd.counterparty
WHEN laytime.counterparty IS NOT NULL THEN
	laytime.counterparty
ELSE
	other.counterparty
END
END AS 'Invoice_Party',
 commodity.cn_name AS 'Commodity_CN',
 commodity.short_name AS 'Commodity',
 shipcse.ship_name AS 'Vesl',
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
 advance.amount AS 'PrePaid_Inv',
 advance.`status` AS 'PrePaid_Inv_Status',
 pro.amount AS 'pro_Inv',
 pro.`status` AS 'pro_Inv_Status',
 pa.amount AS 'pa_Inv',
 pa.`status` AS 'pa_Inv_Status',
 final.amount AS 'final_Inv',
 final.`status` AS 'final_Inv_Status',
 fd.amount AS 'fd_Inv',
 fd.`status` AS 'fd_Inv_Status',
 laytime.amount AS 'laytime_Inv',
 laytime.`status` AS 'laytime_Inv_Status',
 other.invoiceamount AS 'OTHERCOST',
 IFNULL(
	CASE
	WHEN other.`status` NOT LIKE '%已结算' THEN
		other.amount
	END,
	0
) AS 'Unsettled_Cost', 
 IFNULL(
	CASE
	WHEN advance.`status` LIKE '%已结算' THEN
		advance.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pro.`status` LIKE '%已结算' THEN
		pro.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pa.`status` LIKE '%已结算' THEN
		pa.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN final.`status` LIKE '%已结算' THEN
		final.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN fd.`status` LIKE '%已结算' THEN
		fd.invoiceamount
	END,
	0
) + IFNULL(
	CASE
	WHEN laytime.`status` LIKE '%已结算' THEN
		laytime.invoiceamount
	END,
	0
) + IFNULL(
	CASE
	WHEN other.`status` LIKE '%已结算' THEN
		other.invoiceamount
	END,
	0
) AS 'TotalSettled_Value',
 IFNULL(
	CASE
	WHEN advance.`status` NOT LIKE '%已结算' THEN
		advance.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pro.`status` NOT LIKE '%已结算' THEN
		pro.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pa.`status` NOT LIKE '%已结算' THEN
		pa.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN final.`status` NOT LIKE '%已结算' THEN
		final.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN fd.`status` NOT LIKE '%已结算' THEN
		fd.invoiceamount
	END,
	0
) + IFNULL(
	CASE
	WHEN laytime.`status` NOT LIKE '%已结算' THEN
		laytime.invoiceamount
	END,
	0
) + IFNULL(
	CASE
	WHEN other.`status` NOT LIKE '%已结算' THEN
		other.invoiceamount
	END,
	0
) AS 'Outstanding',crf.qp_start_time AS 'QPStartTime',crf.qp_end_time AS 'QPEndTime'
FROM
	contractresource
LEFT JOIN  contractresource cr ON contractresource.counterparty_resource = cr.id
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id /*预付款发票*/
LEFT JOIN (
	SELECT
		advance2.contractresource_id,
		SUM(advance2.amount) AS 'amount',
		GROUP_CONCAT(
			advance2.`status` SEPARATOR '\\'
		) AS 'status',
		advance2.update_time,
		advance2.counterparty,
		advance2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN advance1.payment_role=191 THEN 0-advance1.amount
				ELSE advance1.amount END AS 'amount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					advance1.`status`
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					advance1.`status`
				)
			ELSE
				advance1.`status`
			END AS 'status',
			advance1.update_time,
			advance1.counterparty,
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
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 140 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) advance1 ON advance1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 252
			GROUP BY contract_invoice.id
		) advance2
	GROUP BY
		advance2.contractresource_id
	ORDER BY
		advance2.contractresource_id
) advance ON advance.contractresource_id = contractresource.id /*首款发票*/
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount',
		GROUP_CONCAT(pro2.`status` SEPARATOR '\\') AS 'status',
		pro2.update_time,
		pro2.counterparty,
		pro2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=191 THEN 0-pro1.amount
				ELSE pro1.amount END AS 'amount',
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
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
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
		GROUP_CONCAT(pa2.`status` SEPARATOR '\\') AS 'status',
		pa2.update_time,
		pa2.counterparty,
		pa2.contract_id
	FROM
		(
			SELECT
			contract_cost.contractresource_id,
			CASE WHEN pa1.payment_role=191 THEN 0-pa1.amount
			ELSE pa1.amount END AS 'amount',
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
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (62, 63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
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
		GROUP_CONCAT(
			final2.`status` SEPARATOR '\\'
		) AS 'status',
		final2.update_time,
		final2.counterparty,
		final2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=191 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount',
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
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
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
				CASE WHEN fd1.invoice_type_id IN (141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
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
			contract_cost
		LEFT JOIN contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_type_id,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		) fd1 ON fd1.id = contract_invoice_detail.invoice_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,130)
		AND contract_cost.cost_type = 288
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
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
				CASE WHEN laytime1.invoice_type_id IN (141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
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
			contract_cost
		LEFT JOIN contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.invoice_type_id,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		) laytime1 ON laytime1.id = contract_invoice_detail.invoice_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_status IN (129,374)
		AND contract_cost.cost_type IN (251, 290)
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
				CASE WHEN other1.invoice_type_id IN (141,155,156) THEN 0
				ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END END AS 'invoiceamount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					other1.`status`
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					other1.`status`
				)
			ELSE
				other1.`status`
			END AS 'status',
			other1.update_time,
			other1.counterparty,
			contract_cost.contract_id
		FROM
			contract_cost
		LEFT JOIN contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.invoice_type_id,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
				'已出票'
			ELSE
				'未出票'
			END
			END AS 'status',
			company.company_code AS 'counterparty'
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		) other1 ON other1.id = contract_invoice_detail.invoice_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_type NOT IN (288,251,290,29,142,144,252,31)
		AND contract_cost.cost_status IN (129,374)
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
		cc.company_code AS 'counterparty_name',
		rc.company_code AS 'Regard_As'
	FROM
		contract
	LEFT JOIN company cc ON cc.id = contract.counterparty_id
	LEFT JOIN company rc ON rc.id = contract.regard_counterparty_id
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
--
LEFT JOIN (
	SELECT 
		it.resource_id,
		GROUP_CONCAT(DISTINCT it.export_inv_status SEPARATOR ' / ') AS export_inv_warning,
		GROUP_CONCAT(DISTINCT it.export_inv_due_date SEPARATOR ' / ') AS export_inv_due_date
	FROM (
		SELECT
			ii.resource_id,
			ii.export_inv_due_date,
			CASE WHEN ii.export_inv_due_date IS NULL OR today <= ii.export_inv_due_date THEN
						CASE WHEN ii.inv_complete_date IS NULL THEN 'In OF Date Not Completed' ELSE 'In OF Date Completed' END
					ELSE
						CASE WHEN ii.inv_complete_date IS NULL THEN 'Out OF Date Not Completed'
						ELSE
							CASE WHEN ii.inv_complete_date > ii.export_inv_due_date  THEN 'Out OF Date Completed' ELSE 'In OF Date Completed' END
						END
					END export_inv_status
		FROM  (
			SELECT
				r.id AS resource_id,
				DATE_ADD(iah.inv_approve_date ,INTERVAL 6 DAY) AS export_inv_due_date,
				CURDATE() as today,
				ich.inv_complete_date
			FROM contract c
			LEFT JOIN contractresource r ON  c.id = r.contract_id
			LEFT JOIN contract_cost co ON CASE WHEN co.contractresource_id IS NULL THEN co.contract_id = c.id ELSE co.contractresource_id = r.id END
			LEFT JOIN contract_invoice_detail d ON co.id = d.cost_id
			LEFT JOIN  contract_invoice i ON d.invoice_id = i.id AND i.invoice_type_id in(155, 156)
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_approve_date
				FROM contract_invoice_history h			
				WHERE h.invoice_status_id = 62
				GROUP BY h.contract_invoice_id
			) iah ON iah.contract_invoice_id = i.id
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_complete_date
				FROM contract_invoice_history h
				WHERE h.invoice_status_id = 64 OR h.invoice_status_id = 154
				GROUP BY h.contract_invoice_id
			) ich ON ich.contract_invoice_id = i.id
			WHERE c.role_id = 2 
		) ii
	)it
	GROUP BY it.resource_id
) ev ON ev.resource_id = contractresource.id
--
WHERE
	contractall.role_id = 2
AND contractall.status_id IN (3,4,5,6,7,14,15,17,18,25) 
ORDER BY
	contractall.contract_id DESC

