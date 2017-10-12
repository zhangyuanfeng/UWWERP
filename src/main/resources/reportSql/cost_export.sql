SELECT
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
 IFNULL(advance.amount, 0) + IFNULL(pro.amount, 0) + IFNULL(pa.amount, 0) + IFNULL(final.amount, 0) AS 'OTHERCOST',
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
) h2o ON h2o.contractresource_id = contractresource.id
/*预付款发票*/
LEFT JOIN (
	SELECT
		advance.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				advance.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					advance.`status`
				)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT(
					'未确认',
					advance.`status`
				)
			ELSE
				advance.`status`
			END AS 'status',
			advance.update_time,
			advance.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 140
		) advance ON advance.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		ORDER BY
			advance.update_time DESC
		) advance
	GROUP BY
		advance.contractresource_id
	ORDER BY
		advance.update_time
) advance ON advance.contractresource_id = contractresource.id /*首款发票*/
LEFT JOIN (
	SELECT
		pro.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				pro.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', pro.`status`)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT('未确认', pro.`status`)
			ELSE
				pro.`status`
			END AS 'status',
			pro.update_time,
			pro.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 141
		) pro ON pro.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		ORDER BY
			pro.update_time DESC
		) pro
	GROUP BY
		pro.contractresource_id
	ORDER BY
		pro.update_time
) pro ON pro.contractresource_id = contractresource.id /*二次发票*/
LEFT JOIN (
	SELECT
		pa.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				pa.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', pa.`status`)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT('未确认', pa.`status`)
			ELSE
				pa.`status`
			END AS 'status',
			pa.update_time,
			pa.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155
		) pa ON pa.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		ORDER BY
			pa.update_time DESC
		) pa
	GROUP BY
		pa.contractresource_id
	ORDER BY
		pa.update_time
) pa ON pa.contractresource_id = contractresource.id /*尾款发票*/
LEFT JOIN (
	SELECT
		final.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				final.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', final.`status`)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT('未确认', final.`status`)
			ELSE
				final.`status`
			END AS 'status',
			final.update_time,
			final.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156
		) final ON final.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		ORDER BY
			final.update_time DESC
		) final
	GROUP BY
		final.contractresource_id
	ORDER BY
		final.update_time
) final ON final.contractresource_id = contractresource.id /*FreightDiff*/
LEFT JOIN (
	SELECT
		fd.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				fd.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT('已确认', fd.`status`)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT('未确认', fd.`status`)
			ELSE
				fd.`status`
			END AS 'status',
			fd.update_time,
			fd.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		) fd ON fd.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_type = 288
		ORDER BY
			fd.update_time DESC
		) fd
	GROUP BY
		fd.contractresource_id
	ORDER BY
		fd.update_time
) fd ON fd.contractresource_id = contractresource.id /*LAYTIME*/
LEFT JOIN (
	SELECT
		laytime.*
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				laytime.amount,
				CASE
			WHEN contract_cost.cost_status = 129 THEN
				CONCAT(
					'已确认',
					laytime.`status`
				)
			WHEN contract_cost.cost_status in (127,374) THEN
				CONCAT(
					'未确认',
					laytime.`status`
				)
			ELSE
				laytime.`status`
			END AS 'status',
			laytime.update_time,
			laytime.counterparty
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
			WHEN contract_invoice.invoice_status_id IN (64, 152, 153) THEN
				'已出票'
			ELSE
				CASE 
					WHEN contract_invoice.invoice_type_id=157 THEN '已单独出票'
					ELSE
					'未出票'
				END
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
				contract_payment.payment_status in (38,246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		) laytime ON laytime.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL
		AND contract_cost.cost_type IN (251, 290)
		ORDER BY
			laytime.update_time DESC
		) laytime
	GROUP BY
		laytime.contractresource_id
	ORDER BY
		laytime.update_time
) laytime ON laytime.contractresource_id = contractresource.id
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