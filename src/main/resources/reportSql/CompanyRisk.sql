select distinct c.id contractId,ct.team_name profit_center,
CASE WHEN ccr.resource_ref is not null then ccr.resource_ref else cr.resource_ref end resourceRef,
regard_c.company_code regards, cr.ship ship,
case when c.role_id = 1 then '进口' else '出口' end AS role,
offer_c.company_code AS offerParty, c.offer_confirmation_date offerDate,
contract_c.company_name company , c.contract_sign_deadline signDueDate, c.signed_date signDate,
lc_c.company_code lcParty, case when c.role_id = 2 AND c.payment_term_id IN (12,277) then crf.lc_due_date end lcDueDate, case when c.role_id = 2 then lc_issue.lc_issue_date end lcIssueDate, 0 lcdiff,
payment_c.company_code paymentParty, invoice.remain,invoice.invoice_ref invoiceRef, invoice.`STATUS` invoiceStatus, invoice.paydate,invoice.payment_due_date paymentDueDate,
case when obl.contractresource_id is null then '否' else '是' end obl,case when c.role_id = 2 AND c.payment_term_id IN (11) then crf.lc_due_date end ttDueDate, item.name paymentMode
FROM
contract c
LEFT JOIN item on item.id = c.payment_term_id
LEFT JOIN company regard_c on regard_c.id = c.regard_counterparty_id
LEFT JOIN contractresource cr on cr.contract_id = c.id
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN company offer_c on offer_c.id = c.offer_counterparty_id
LEFT JOIN company contract_c on contract_c.id = c.counterparty_id
LEFT JOIN company lc_c on lc_c.id = c.ship_counterparty_id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id
LEFT JOIN company_team ct on ct.id = c.profit_center_id
LEFT JOIN (
select cr.id, MAX(lc.lc_date) lc_issue_date from letterofcredit lc
LEFT JOIN lc_resource_mapping lrm on lrm.lc_id = lc.id
LEFT JOIN contractresource cr on lrm.resource_id = cr.id
WHERE lc.status_id in (121,122,376) GROUP BY cr.id
) lc_issue on lc_issue.id = cr.id
LEFT JOIN company payment_c on payment_c.id = c.invoice_counterparty_id
LEFT JOIN (select distinct contractresource_id,
CASE WHEN payment_role = 191 then ROUND(amount*-1 + IFNULL(payamount,0),2) ELSE ROUND(amount - IFNULL(payamount,0),2) END
 remain, invoice.invoice_ref,
payment_due_date  payment_due_date,
paydate  paydate,
CONCAT(
CASE WHEN invoice_type_id = 155 THEN '二次' ELSE CASE WHEN invoice_type_id = 156 THEN '尾款' ELSE type END END,
CASE WHEN ABS(amount - payamount) < 0.01 THEN '已结' ELSE CASE WHEN invoice_status_id = 64 THEN '确认' ELSE '未确认' END END ) STATUS
FROM 
(select distinct civ.invoice_ref,civ.id,civ.invoice_type_id,civ.invoice_status_id,cc.contractresource_id, civ.amount, civ.payment_role, 
payment.payamount,payment.paydate,civ.payment_due_date, item.description type FROM
contract_invoice civ
INNER JOIN contract_invoice_detail cid ON civ.id = cid.invoice_id
INNER JOIN contract_cost cc ON cc.id = cid.cost_id 
LEFT JOIN item ON cc.cost_type = item.id
LEFT JOIN (
select cpd.contract_invoice_id, ROUND(SUM(cpd.amount),2) payamount,MAX(cp.payment_date) paydate from contract_payment_detail cpd
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
WHERE cp.payment_status = '38' GROUP BY cpd.contract_invoice_id
) payment on payment.contract_invoice_id = civ.id
WHERE civ.invoice_status_id <> 67 and (civ.payment_mode_id = 354 OR civ.payment_mode_id = 11 OR civ.payment_mode_id IS null))  invoice 
WHERE contractresource_id is not null) invoice ON invoice.contractresource_id = cr.id
LEFT JOIN (select DISTINCT contractresource_id FROM
contract_shipment_event where event_id = 184) obl ON obl.contractresource_id = cr.id
WHERE c.status_id IN (1,3,4,5,6,7,11,14,15,17,18) AND cr.resource_ref is not null 