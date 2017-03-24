SELECT
	company.company_name AS 'CUSTOMER',
	cpname.company_name AS 'COUNTE_RPARTY',
	(
		SUM(contract_cost.amount) - cpamount.iamount
	) AS 'Unpaid_Payment',
	weekpayment.iamount AS 'Last Friday',
	(
		SUM(contract_cost.amount) - cpamount.iamount - weekpayment.iamount
	) AS 'BALANCE',
	CASE
WHEN refpayment.iamount IS NOT NULL THEN
	TRIM(GROUP_CONCAT(
		contractresource.resource_ref
	))
END AS 'RESOURCE_REFS'
FROM
	contract_cost
LEFT JOIN (
	SELECT
		contractresource.id,
		contract.regard_counterparty_id,
		company.company_name
	FROM
		contract
	INNER JOIN contractresource ON contract.id = contractresource.contract_id
	INNER JOIN company ON company.id = contract.regard_counterparty_id
) AS cpname ON cpname.id = contract_cost.contractresource_id
LEFT JOIN company ON company.id = contract_cost.counterparty_id
LEFT JOIN contractresource ON contractresource.id = contract_cost.contractresource_id
LEFT JOIN (
	SELECT
		SUM(
			contract_invoice_detail.amount
		) AS cpamount,
		invoiceamount.amount AS iamount,
		contract_invoice_detail.*
	FROM
		contract_invoice_detail
	LEFT JOIN (
		SELECT
			SUM(contract_payment.amount) AS amount,
			contract_payment_detail.contract_invoice_id
		FROM
			contract_payment
		INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
		WHERE
			contract_payment.payment_status = 38
		GROUP BY
			contract_invoice_id
	) AS invoiceamount ON invoiceamount.contract_invoice_id = contract_invoice_detail.invoice_id
	GROUP BY
		contract_invoice_detail.cost_id
) AS cpamount ON cpamount.cost_id = contract_cost.id
LEFT JOIN (
	SELECT
		SUM(
			contract_invoice_detail.amount
		) AS cpamount,
		invoiceamount.amount AS iamount,
		contract_invoice_detail.*
	FROM
		contract_invoice_detail
	LEFT JOIN (
		SELECT
			SUM(contract_payment.amount) AS amount,
			contract_payment_detail.contract_invoice_id
		FROM
			contract_payment
		INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
		WHERE
			contract_payment.payment_status = 38
		AND contract_payment.update_time <= subdate(
			subdate(
				CURDATE(),
				date_format(CURDATE(), '%w') - 6
			),
			7
		)
		GROUP BY
			contract_invoice_id
	) AS invoiceamount ON invoiceamount.contract_invoice_id = contract_invoice_detail.invoice_id
	GROUP BY
		contract_invoice_detail.cost_id
) AS weekpayment ON weekpayment.cost_id = contract_cost.id
LEFT JOIN (
	SELECT
		SUM(
			contract_invoice_detail.amount
		) AS cpamount,
		invoiceamount.amount AS iamount,
		contract_invoice_detail.*
	FROM
		contract_invoice_detail
	LEFT JOIN (
		SELECT
			SUM(contract_payment.amount) AS amount,
			contract_payment_detail.contract_invoice_id
		FROM
			contract_payment
		INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
		WHERE
			contract_payment.payment_status = 38
		AND contract_payment.update_time BETWEEN subdate(
			subdate(
				CURDATE(),
				date_format(CURDATE(), '%w') - 6
			),
			7
		)
		AND CURDATE()
		AND contract_payment.amount != NULL
		GROUP BY
			contract_invoice_id
	) AS invoiceamount ON invoiceamount.contract_invoice_id = contract_invoice_detail.invoice_id
	GROUP BY
		contract_invoice_detail.cost_id
) AS refpayment ON refpayment.cost_id = contract_cost.id
GROUP BY
	contract_cost.counterparty_id
ORDER BY company.company_name