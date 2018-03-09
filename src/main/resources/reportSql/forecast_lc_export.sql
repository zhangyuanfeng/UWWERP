select contractRef,counterParty,resourceRef,provisionalUnitPrice,provisonalTotalAmount,finalUnitPrice,finalTotalAmount,lcUnitPrice
,lcAmount,lcPositiveTolerance,lcNegativeTolerance,concat(highalarm,lowalarm) as alarm,qp_start_time,qp_end_time  from 
(select c.contract_id as contractRef,
cm.company_code as counterParty,
CASE c.role_id
			WHEN 1 THEN
				cr.resource_ref
			ELSE
				ccr.resource_ref End as resourceRef,
crf.pro_unit_price as provisionalUnitPrice,
crf.pro_price as provisonalTotalAmount,
crf.final_unit_price as finalUnitPrice,
crf.final_price as finalTotalAmount,
lcr.provisional_price as lcUnitPrice,
lcr.amount as lcAmount,
lcr.quantity_positive_tolerance as lcPositiveTolerance,
lcr.quantity_negative_tolerance as lcNegativeTolerance,
CASE (crf.final_unit_price > 0 AND crf.final_unit_price > lcr.provisional_price * (100 + lcr.quantity_positive_tolerance)/100 ) OR
			(crf.final_unit_price = 0 AND crf.pro_unit_price > lcr.provisional_price * (100 + lcr.quantity_positive_tolerance)/100 ) 
		WHEN 1 THEN 'Low'
			ELSE '' end as highalarm,
CASE (crf.final_unit_price > 0 AND crf.final_unit_price < lcr.provisional_price * (100 - lcr.quantity_negative_tolerance)/100) OR
			(crf.final_unit_price = 0 AND crf.pro_unit_price < lcr.provisional_price * (100 - lcr.quantity_negative_tolerance)/100 )
		WHEN 1 THEN 'High'
			ELSE '' end as lowalarm,
crf.qp_start_time,crf.qp_end_time,c.trader_id,c.cost_center,c.profit_center_id,c.update_time
from contract_resource_forcast crf
LEFT JOIN lc_resource_mapping lcr on crf.contract_resource_id = lcr.resource_id
LEFT JOIN contractresource cr on cr.id = crf.contract_resource_id
LEFT JOIN letterofcredit lc on lc.id = lcr.lc_id
LEFT JOIN contract c on c.id = cr.contract_id
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN company cm on cm.id = c.counterparty_id
LEFT JOIN (
select ci.id,cc.contractresource_id as invoiceresource from contract_invoice ci 
LEFT JOIN contract_invoice_detail cid on ci.id = cid.invoice_id
LEFT JOIN contract_cost cc on cid.cost_id = cc.id
where ci.invoice_type_id = 156 and (ci.invoice_status_id in(63,64,153,154) )
) as fci ON fci.invoiceresource = cr.id
WHERE lc.status_id = 121 and fci.id is null and c.role_id = 2) as querysql