SELECT DISTINCT
	contractresource.id AS 'ID',
	SUBSTR(contractresource.resource_ref,2,4) AS 'resouce_month',
	contractall.cost_center_name AS 'COST_CONTER',
	contractall.counterparty_name AS 'SELLER',
	contractresource.resource_ref AS 'SCTRREF',
	contractresource.ship AS 'VESSEL_NAME',
	cpidTocsid.username AS 'BUYER',
  ROUND(buy_lt.amount,2)  'BUYERPayment',
  ROUND(sell_lt.amount,2)  'SELLERPayment'
 FROM
	contractresource
INNER JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		company_team.team_name AS 'cost_center_name',
		contract_status.status_name AS 'ImpCrt_Status'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN contract_status ON contract_status.id = contract.status_id
	WHERE
		contract.role_id = 1
	AND contract_status.active_resource_flag > 1
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN contract crt ON crt.id = contractresource.contract_id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				contract.id,
				contract.contract_id,
				contract.counterparty_id,
				contract.operation_user_id,
				contract.payment_term_id,
				contract.profit_center_id,
				contractresource.id AS ci,
				contractresource.counterparty_resource,
				contract.regard_counterparty_id,
				company.company_name AS username,
				contractresource.price_short_form AS buyPSF,
				contract_status.status_name AS 'ExpCrt_Status'
			FROM
				contract
			INNER JOIN contractresource ON contractresource.contract_id = contract.id
			LEFT JOIN company ON company.id = contract.regard_counterparty_id
			LEFT JOIN contract_status ON contract_status.id = contract.status_id
			WHERE
				contract.role_id = 2
			AND (contract_status.active_resource_flag > 1 or contract_status.id = 7 )
			AND contractresource.counterparty_resource IS NOT NULL
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						contract.id,
						contractresource.id AS ci,
						contractresource.counterparty_resource,
						contract.regard_counterparty_id,
						company.company_name AS username,
						contractresource.price_short_form AS buyPSF
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
					LEFT JOIN company ON company.id = contract.regard_counterparty_id
					WHERE
						contract.role_id = 2
					AND contractresource.counterparty_resource IS NOT NULL
				) t2
			WHERE
				t2.counterparty_resource = t1.ci
		)
) cpidTocsid ON cpidTocsid.counterparty_resource = contractresource.id
AND cpidTocsid.counterparty_resource IS NOT NULL
LEFT JOIN (	SELECT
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
	) invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id
	WHERE
		contract_payment.payment_status = 38
	GROUP BY
		invoiceResource.contractresource_id) buy_lt ON buy_lt.contractresource_id = contractresource.id
LEFT JOIN (	SELECT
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
	) invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id
	WHERE
		contract_payment.payment_status = 38
	GROUP BY
		invoiceResource.contractresource_id) sell_lt ON sell_lt.contractresource_id = cpidTocsid.ci