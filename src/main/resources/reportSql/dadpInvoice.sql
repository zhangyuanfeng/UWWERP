select ci.invoice_ref, company.company_name_cn,item.`name` ,ci.amount,payment.payamount,
case WHEN ci.amount <= payment.payamount then 'Settled' 
ELSE CASE WHEN payment.payamount is not null then 'Partial Settle'
ELSE 'UnSettle' END END 'paymentStatus'
from contract_invoice ci
LEFT JOIN company on company.id = ci.counterparty_id
LEFT JOIN item on item.id = ci.invoice_type_id 
LEFT JOIN (select cpd.contract_invoice_id,sum(cpd.amount) payamount from 
contract_payment_detail cpd 
LEFT JOIN contract_payment cp on cpd.payment_id = cp.id
where cp.payment_status = 38 group by cpd.contract_invoice_id
) payment on payment.contract_invoice_id = ci.id
where ci.payment_mode_id = 395 AND counterparty_id in (2,409,2573,2720,2928,2943,2449,2457,2632,1248,2758) 
and ci.invoice_status_id in (63,64)