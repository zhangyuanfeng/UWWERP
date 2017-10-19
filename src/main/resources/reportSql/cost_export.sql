SELECT distinct 
	contractall.contract_id AS 'Crt_No.',
	cr_ref.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
	contractall.Regard_As,
	CASE
WHEN final.counterparty IS NOT NULL THEN
	final.counterparty
ELSE
	CASE
WHEN pa.counterparty IS NOT NULL THEN
	pa.counterparty
ELSE
	pro.counterparty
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
 advance.amount AS 'PrePaid_Inv',
 advance. STATUS AS 'PrePaid_Inv_Status',
 pro.amount AS 'pro_Inv',
 pro. STATUS AS 'pro_Inv_Status',
 pa.amount AS 'pa_Inv',
 pa. STATUS AS 'pa_Inv_Status',
 final.amount AS 'final_Inv',
 final. STATUS AS 'final_Inv_Status',
 fd.amount AS 'fd_Inv',
 fd. STATUS AS 'fd_Inv_Status',
 laytime.amount AS 'laytime_Inv',
 laytime. STATUS AS 'laytime_Inv_Status',
 other.amount AS 'OTHERCOST',
 IFNULL(
	CASE
	WHEN advance. STATUS NOT LIKE '%已结算' THEN
		advance.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pro. STATUS NOT LIKE '%已结算' THEN
		pro.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pa. STATUS NOT LIKE '%已结算' THEN
		pa.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN final. STATUS NOT LIKE '%已结算' THEN
		final.amount
	END,
	0
) AS 'Unsettled_Cost',
 IFNULL(
	CASE
	WHEN advance. STATUS LIKE '%已结算' THEN
		advance.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pro. STATUS LIKE '%已结算' THEN
		pro.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pa. STATUS LIKE '%已结算' THEN
		pa.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN final. STATUS LIKE '%已结算' THEN
		final.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN fd. STATUS LIKE '%已结算' THEN
		fd.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN laytime. STATUS LIKE '%已结算' THEN
		laytime.amount
	END,
	0
) AS 'TotalSettled_Value',
 IFNULL(
	CASE
	WHEN advance. STATUS NOT LIKE '%已结算' THEN
		advance.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pro. STATUS NOT LIKE '%已结算' THEN
		pro.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN pa. STATUS NOT LIKE '%已结算' THEN
		pa.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN final. STATUS NOT LIKE '%已结算' THEN
		final.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN fd. STATUS NOT LIKE '%已结算' THEN
		fd.amount
	END,
	0
) + IFNULL(
	CASE
	WHEN laytime. STATUS NOT LIKE '%已结算' THEN
		laytime.amount
	END,
	0
) AS 'Outstanding'
FROM
	contractresource
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.role_id,
		cc.company_code AS 'counterparty_name',
		rc.company_code AS 'Regard_As',
		shipcse.ship_name AS 'ship_name'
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
) h2o ON h2o.contractresource_id = contractresource.id /*预付款发票*/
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
				CASE WHEN contract_cost.payment_role=191 THEN 0-advance1.amount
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
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
			invoice_type_id = 140
		) advance1 ON advance1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
		) advance2
	GROUP BY
		advance2.contract_id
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
				CASE WHEN contract_cost.payment_role=191 THEN 0-pro1.amount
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
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
			invoice_type_id = 141
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
		) pro2
	GROUP BY
		pro2.contract_id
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
				CASE WHEN contract_cost.payment_role=191 THEN 0-pa1.amount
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
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
			invoice_type_id = 155
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
		) pa2
	GROUP BY
		pa2.contract_id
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
				CASE WHEN contract_cost.payment_role=191 THEN 0-final1.amount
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
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
			invoice_type_id = 156
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
		) final2
	GROUP BY
		final2.contract_id
	ORDER BY
		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id /*FreightDiff*/
LEFT JOIN (
	SELECT
		fd2.contractresource_id,
		SUM(fd2.amount) AS 'amount',
		GROUP_CONCAT(fd2.`status` SEPARATOR '\\') AS 'status',
		fd2.update_time,
		fd2.counterparty,
		fd2.contract_id
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
				ELSE contract_cost.amount END AS 'amount',
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', fd1.`status`)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT('未确认', fd1.`status`)
			ELSE
				fd1.`status`
			END AS 'status',
			fd1.update_time,
			fd1.counterparty,
			contract_cost.contract_id
		FROM
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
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
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					laytime1.`status`
				)
			WHEN contract_cost.cost_status = 374 THEN
				CONCAT(
					'未确认',
					laytime1.`status`
				)
			ELSE
				laytime1.`status`
			END AS 'status',
			laytime1.update_time,
			laytime1.counterparty,
			contract_cost.contract_id
		FROM
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_type IN (251, 290)
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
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
			contract_invoice_detail
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				CASE
			WHEN payment.amount IS NOT NULL THEN
				'已结算'
			ELSE
				CASE
			WHEN contract_invoice.invoice_status_id IN (63, 64, 152, 153) THEN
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
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_type NOT IN (288,251,290,29,142,144,252,31)
		GROUP BY
			contract_cost.contractresource_id
		ORDER BY
			contract_cost.cost_stage_id DESC
		) other2
	GROUP BY
		other2.contractresource_id
	ORDER BY
		other2.contractresource_id
) other ON other.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.id,
		contractresource.resource_ref
	FROM
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
) cr_ref ON cr_ref.id = contractresource.id
WHERE
	contractall.role_id = 2
AND contractresource.id IN (
	SELECT DISTINCT
		(
			contract_cost.contractresource_id
		)
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status IN (129, 374)
)