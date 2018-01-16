select buy_id,GROUP_CONCAT(Sell_To SEPARATOR '\/') AS 'Sell_To',GROUP_CONCAT(Sell_Price SEPARATOR '\/') AS 'Sell_Price',
SUM(ExportAmount) AS 'ExportAmount',
GROUP_CONCAT(DATE_FORMAT(qp_start_time,'%Y-%m-%d') SEPARATOR '\/') AS 'SellQPStart',
GROUP_CONCAT(DATE_FORMAT(qp_end_time,'%Y-%m-%d') SEPARATOR '\/') AS 'SellQPEnd',
GROUP_CONCAT(final_unit_price SEPARATOR '\/') AS 'SellForcast',
GROUP_CONCAT(pricecenter_mtd SEPARATOR '\/') AS 'SellMTD'
FROM
(SELECT
		cr.buy_id AS 'buy_id',
		cr.id AS 'sell_id',
		contractall.company_code AS 'Sell_To',
		cr.price_short_form AS 'Sell_Price',
		IFNULL(final.amount, 0)+ IFNULL(pa.amount, 0)+ IFNULL(pro.amount, 0) AS 'ExportAmount',
crf.qp_start_time,crf.qp_end_time,crf.final_unit_price,crf.pricecenter_mtd
	FROM
	(
			SELECT
				cr.id AS 'id',
				contractresource.id AS 'buy_id',
				cr.price_short_form,
				contractresource.resource_ref AS 'resource_ref',
				cr.contract_id
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*下家*/
	LEFT JOIN (
		SELECT
			contract.id,
			contract.role_id,
			contract.status_id,
			company.company_code
		FROM
			contract
		LEFT JOIN company ON company.id = contract.regard_counterparty_id
	) contractall ON contractall.id = cr.contract_id 
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=191 THEN 0-pro1.amount
				ELSE pro1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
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
			invoice_type_id = 141 AND invoice_status_id IN (63, 64, 152, 153)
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
) pro ON pro.contractresource_id = cr.id /*二次发票*/
LEFT JOIN (
	SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pa1.payment_role=191 THEN 0-pa1.amount
				ELSE pa1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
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
			invoice_type_id = 155 AND invoice_status_id IN (63, 64, 152, 153)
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
) pa ON pa.contractresource_id = cr.id /*尾款发票*/
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=191 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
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
			invoice_type_id = 156 AND invoice_status_id IN (63, 64, 152, 153)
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
) final ON final.contractresource_id = cr.id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id
WHERE
contractall.role_id = 2 AND
contractall.status_id not in (7,8,9,10,11,12,13)
)sell GROUP BY buy_id