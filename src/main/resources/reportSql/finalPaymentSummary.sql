SELECT
	t2.Invoice_Party as 'invoiceParty',
	SUM(
		CASE
		WHEN t2.role_id = 1 THEN
			t2.Outstanding
		END
	) AS 'importOutstanding',
	SUM(
		CASE
		WHEN t2.role_id = 2 THEN
			t2.Outstanding
		END
	) AS 'exportOutstanding'
FROM
	(
		SELECT
			*
		FROM
			(
				SELECT
					ci.Invoice_Party,
					cr.role_id,
					ci.Outstanding AS 'Outstanding',
					cid.contractresource_id
				FROM
					(
						SELECT
							contract_invoice_detail.*, contract_cost.contractresource_id,
							contract_invoice.update_time,
							CASE
						WHEN contract_cost.cost_type = 288 THEN
							(
								CASE
								WHEN contract_cost.payment_role = 191 THEN
									0 - contract_cost.amount
								WHEN contract_cost.payment_role = 192 THEN
									contract_cost.amount
								END
							)
						END AS 'fd_amount',
						CASE
					WHEN contract_cost.cost_type IN (251, 290) THEN
						(
							CASE
							WHEN contract_cost.payment_role = 191 THEN
								0 - contract_cost.amount
							WHEN contract_cost.payment_role = 192 THEN
								contract_cost.amount
							END
						)
					END AS 'laytime_amount'
					FROM
						contract_invoice_detail
					LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_detail.invoice_id
					LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
					ORDER BY
						contract_invoice.update_time DESC
					) cid
				LEFT JOIN (
					SELECT
						contractresource.id,
						contractall.role_id
					FROM
						contractresource
					LEFT JOIN (
						SELECT
							contract.id,
							contract.role_id
						FROM
							contract
					) contractall ON contractresource.contract_id = contractall.id
				) cr ON cr.id = cid.contractresource_id
				LEFT JOIN (
					SELECT
						contract_invoice.id,
						company.company_code AS 'Invoice_Party',
						contract_invoice.invoice_ref,
						CASE
					WHEN cpd.amount IS NULL THEN
						contract_invoice.amount
					ELSE
						contract_invoice.amount - cpd.amount
					END AS 'Outstanding'
					FROM
						contract_invoice
					LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
					LEFT JOIN company ON company.id = contract_invoice.counterparty_id
					LEFT JOIN (
						SELECT
							SUM(
								contract_payment_detail.amount
							) AS 'amount',
							contract_payment_detail.contract_invoice_id
						FROM
							contract_payment_detail
						LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
						WHERE
							contract_payment.payment_status = 38
						GROUP BY
							contract_payment_detail.contract_invoice_id
					) cpd ON cpd.contract_invoice_id = contract_invoice.id
					WHERE
						(
							contract_invoice.invoice_status_id = 64
							OR contract_invoice.invoice_status_id = 62
							OR contract_invoice.invoice_status_id = 63
							OR contract_invoice.invoice_status_id = 61
							OR contract_invoice.invoice_status_id = 152
							OR contract_invoice.invoice_status_id = 153
							OR contract_invoice.invoice_status_id = 154
						)
					AND ti.id = 156
				) ci ON ci.id = cid.invoice_id
				LEFT JOIN contract_cost cc ON cc.id = cid.cost_id
				WHERE
					cc.cost_status = 129
				AND ci.invoice_ref IS NOT NULL
				GROUP BY
					cid.cost_id
				ORDER BY
					cid.update_time DESC
			) t
		GROUP BY
			t.contractresource_id
	) t2
GROUP BY
	t2.Invoice_Party