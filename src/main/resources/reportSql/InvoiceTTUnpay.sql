select ci.id,ct.team_name,case when c.role_id = 1 then 'Buy' else 'Sell' end role,cr.resource_ref, cti.name AS 'Crt_Type',
case when c.counterparty_id = ci.counterparty_id or c.ship_counterparty_id = ci.counterparty_id or 
c.invoice_counterparty_id = ci.counterparty_id or c.offer_counterparty_id = ci.counterparty_id then cp.company_name_cn else '' end company_name_cn,cipa.payment_status,
icp.company_name,cr.ship,cr.issue_date,`user`.userid,crf.qp_start_time,crf.qp_end_time, ci.create_date invoice_date,
ci.invoice_ref,case when ci.payment_role = 191 THEN ROUND((ci.amount - IFNULL(cibal.payamount , 0 ))*-1,2) else ROUND(ci.amount -IFNULL(cibal.payamount , 0),2) end amount,item.`name`,ci.payment_due_date,ci.update_time,com.description,rc.key_comment comments
from contract_invoice ci
LEFT JOIN contract c on ci.contract_id = c.id
LEFT JOIN item cti on cti.id = c.contract_type_id
LEFT JOIN company_team ct on c.profit_center_id = ct.id
LEFT JOIN (select ci.id,cr.ship,cr.id resource_id,cr.commodity_id,case when ccr.resource_ref is not null then ccr.resource_ref  else cr.resource_ref end as resource_ref,
 bl.issue_date from contract_invoice ci
LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
LEFT JOIN contract_cost cc on cc.id = cid.cost_id
LEFT JOIN contractresource cr on cr.id = cc.contractresource_id
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN bl_resource_mapping brm on brm.resource_id = cr.id
LEFT JOIN ladingbill bl on bl.id = brm.bl_id GROUP BY ci.id
) cr on cr.id = ci.id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.resource_id
LEFT JOIN company cp on cp.id = c.regard_counterparty_id
LEFT JOIN company icp on icp.id = ci.counterparty_id
LEFT JOIN `user` on `user`.id = ci.create_by
LEFT JOIN item on item.id = ci.invoice_type_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN report_comment rc on rc.report_name = 'UnSettle TTInvoice' AND rc.key_name = ci.invoice_ref
LEFT JOIN (select ci.id ,sum(IFNULL(cpd.amount,0)) AS payamount from contract_invoice ci 
LEFT JOIN  contract_payment_detail cpd on cpd.contract_invoice_id = ci.id
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
where ci.invoice_status_id in (63,64) and ci.payment_mode_id in (11,167,354) and (cp.payment_status is null or cp.payment_status = 38 )
group by ci.id ) cibal ON cibal.id = ci.id
LEFT JOIN (select ci.id, item.name payment_status from contract_invoice ci 
LEFT JOIN  contract_payment_detail cpd on cpd.contract_invoice_id = ci.id
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
LEFT JOIN item on item.id = cp.payment_status
where ci.invoice_status_id in (63,64) and ci.payment_mode_id in (11,167,354) and cp.payment_status in (36,37,40) 
group by ci.id ) cipa ON cipa.id = ci.id
where ci.invoice_status_id in (63,64) and ci.payment_mode_id in (11,167,354) and ci.amount - IFNULL(cibal.payamount,0) >= 0.01 
