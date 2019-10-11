select counterparty, ROUND(SUM(amount),2) AS totalAmount, ROUND(SUM(paymentamount),2) AS totalSettle, ROUND(SUM(amount - paymentamount),2) AS balance ,
ROUND(SUM(CASE WHEN invoice_type_id = 141 THEN 0 ELSE amount END),2) AS totalAmountWOP,
ROUND(SUM(CASE WHEN invoice_type_id = 141 THEN 0 ELSE paymentamount END),2) AS totalSettleWOP,
ROUND(SUM(CASE WHEN invoice_type_id = 141 THEN 0 ELSE amount - paymentamount END),2) AS balanceWOP
from 
(		SELECT DISTINCT
				CASE WHEN ccr.resource_ref is not null THEN ccr.resource_ref ELSE cr.resource_ref END AS 'resourceRef',
				contract_invoice.invoice_ref,
				company.company_name AS 'counterparty',
				CASE WHEN contract_invoice.payment_role = 191 THEN 0 - contract_invoice.amount
				ELSE contract_invoice.amount END AS 'amount',
				CASE WHEN contract_invoice.payment_role = 191 THEN 0 - IFNULL(payment.paymentAmount,0)
				ELSE IFNULL(payment.paymentAmount,0) END AS 'paymentamount', contract_invoice.invoice_type_id
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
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
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN contractresource cr ON  cr.id = contract_cost.contractresource_id
		LEFT JOIN contractresource ccr ON ccr.id = cr.counterparty_resource
		WHERE
			invoice_status_id IN (63, 64, 152, 153) AND
			contract_cost.contractresource_id IS NOT NULL
) invoice GROUP BY counterparty
