select team_name,company_name,
SUM(CASE WHEN payment_role = 191 AND invoice_type = 'Final Invoice' THEN 1 ELSE 0 END) FI_AP,
SUM(CASE WHEN payment_role = 192 AND invoice_type = 'Final Invoice' THEN 1 ELSE 0 END) FI_AR,
SUM(CASE WHEN payment_role = 191 AND invoice_type = 'Debit Note' THEN 1 ELSE 0 END) DN_AP,
SUM(CASE WHEN payment_role = 192 AND invoice_type = 'Debit Note' THEN 1 ELSE 0 END) DN_AR,
SUM(CASE WHEN payment_role = 191 AND invoice_type = 'Credit Note' THEN 1 ELSE 0 END) CN_AP,
SUM(CASE WHEN payment_role = 192 AND invoice_type = 'Credit Note' THEN 1 ELSE 0 END) CN_AR,
SUM(CASE WHEN payment_role = 191 AND invoice_type = 'Freight Adjustment' THEN 1 ELSE 0 END) FA_AP,
SUM(CASE WHEN payment_role = 192 AND invoice_type = 'Freight Adjustment' THEN 1 ELSE 0 END) FA_AR,
SUM(CASE WHEN payment_role = 191 AND invoice_type = 'Commercial Invoice' THEN 1 ELSE 0 END) CI_AP,
SUM(CASE WHEN payment_role = 192 AND invoice_type = 'Commercial Invoice' THEN 1 ELSE 0 END) CI_AR,
SUM(CASE WHEN payment_role = 191 AND (invoice_type = 'Demurrage' OR invoice_type = 'Despatch') THEN 1 ELSE 0 END) LT_AP,
SUM(CASE WHEN payment_role = 192 AND (invoice_type = 'Demurrage' OR invoice_type = 'Despatch') THEN 1 ELSE 0 END) LT_AR,
SUM(CASE WHEN payment_role = 191 AND (invoice_type = 'Freight' ) THEN 1 ELSE 0 END) F_AP,
SUM(CASE WHEN payment_role = 192 AND (invoice_type = 'Freight' ) THEN 1 ELSE 0 END) F_AR,
COUNT(distinct contract_id) AS TOTAL_SCORE
FROM 
(select distinct ci.payment_role,co.company_name,ct.team_name,item.`name` invoice_type,c.contract_id from contract_invoice ci 
LEFT JOIN contract c on ci.contract_id = c.id
LEFT JOIN company co on ci.counterparty_id= co.id
LEFT JOIN company_team ct on ct.id = c.profit_center_id
LEFT JOIN item on item.id = ci.invoice_type_id
where ci.id not in
(select distinct ci.id from contract_invoice ci 
LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = ci.id
LEFT JOIN contract_payment cp on cpd.payment_id = cp.id
WHERE  ci.payment_due_date is not null  and cp.payment_status = 38 and cp.payment_date <= ci.payment_due_date) 
AND ci.payment_due_date is not null 
AND ci.invoice_type_id not in (140,141,155,674) AND ct.id is not null
group by ci.payment_role,ct.team_name,item.`name`,c.contract_id,co.company_name) od
group by team_name,company_name