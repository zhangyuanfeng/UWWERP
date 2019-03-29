  SELECT DISTINCT tr.contract_payment_id AS id, cp.company_code AS bank_name, rr.vessl AS vessl, 
				 item.`name` tr_expire_type, tr.expire_event_date AS event_date,
				 tr.expirt_date_number AS tr_expire_days,
				 tr.usage_date AS tr_date, 
				 DATE_FORMAT(tr.expire_date, '%W,%d %M, %Y') AS tr_expire_date, tr.expire_date AS expire_date, report_comment.key_comment comment
				 FROM trust_receipt tr 
				 LEFT JOIN (select cid.invoice_id,cr.ship AS vessl FROM 
				 contract_invoice_detail cid 
				 LEFT JOIN contract_cost cct ON cid.cost_id = cct.id 
				 LEFT JOIN contractresource cr ON cct.contractresource_id = cr.id 
				 GROUP BY cid.invoice_id) AS rr ON tr.contract_invoice_id = rr.invoice_id 
				 LEFT JOIN bank_account ba ON tr.account_id = ba.id 
				 LEFT JOIN company cp ON ba.bank = cp.id 
				 LEFT JOIN item ON tr.expire_date_type = item.id
				 LEFT JOIN report_comment ON report_comment.report_name = 'TR Report' AND report_comment.key_name = tr.contract_payment_id
				 WHERE tr.tr_status != 166 AND rr.vessl is not null