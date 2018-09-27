insert into contract_payment (payment_ref,counterparty,payment_status,amount,currency,lc,create_by,create_time,
payment_role_id)
select DISTINCT s.invoiceref,ci.counterparty_id,'38',ci.amount,ci.currency,ci.lc_id,'6',NOW(),ci.payment_role from settleinovice s
LEFT JOIN contract_invoice ci 
on s.invoiceref = ci.invoice_ref where ci.invoice_status_id in (63,64);


insert into contract_payment_detail (amount,contract_invoice_id,currency,payment_id)
select ci.amount,ci.id,ci.currency,cp.id from settleinovice s
LEFT JOIN (select contract_invoice.amount,contract_invoice.id,contract_invoice.currency,contract_invoice.invoice_ref from contract_invoice 
where contract_invoice.invoice_status_id in (63,64)
group by contract_invoice.invoice_ref ) as ci 
on s.invoiceref = ci.invoice_ref
LEFT JOIN contract_payment cp on s.invoiceref = cp.payment_ref