SELECT
	contract_payment.create_time AS 'DATE',
	TRIM(CONCAT_WS(
		"/",
		selfcompany.company_name,
		company.company_name
	)) AS 'CUSTOMER',
	contract_payment.amount AS 'AMOUNT',
	ref.resource_ref AS 'RESOURCE_REF',
	ref.description AS 'INVOICE_PROPERTY',
	CASE ref.cost_type
WHEN 251 THEN
	ref.description
END AS 'OTHER_PAYMENT',
contract_payment.detail AS 'REMARK'
FROM
	contract_payment
LEFT JOIN company ON company.id = contract_payment.counterparty
LEFT JOIN company selfcompany ON selfcompany.id = contract_payment.request_user
LEFT JOIN (
	SELECT
		t1.payment_id,
		TRIM(
			GROUP_CONCAT(t1.resource_ref)
		) AS resource_ref,
		t1.cost_type,
		t1.description
	FROM
		(
			SELECT DISTINCT
				(
					contractresource.resource_ref
				),
				pc.payment_id,
				contract_cost.cost_type,
				item.description
			FROM
				contract_cost
			LEFT JOIN (
				SELECT
					contract_payment_detail.payment_id,
					contract_invoice_detail.cost_id,
					contract_invoice_detail.invoice_id
				FROM
					contract_payment_detail
				LEFT JOIN contract_invoice_detail ON contract_payment_detail.contract_invoice_id = contract_invoice_detail.invoice_id
			) AS pc ON pc.cost_id = contract_cost.id
			LEFT JOIN contractresource ON contractresource.id = contract_cost.contractresource_id
			LEFT JOIN item ON item.id = contract_cost.cost_type
		) t1
	GROUP BY
		t1.payment_id
) ref ON ref.payment_id = contract_payment.id