select DISTINCT ct.`name` contractType,com.short_name commodity,cr.resource_ref resourceRef,cp.company_name ctrParty ,cpr.company_name regardAs,cr.ship vesl,
dd.blDate ,dd.blQty,dd.shortname dischargePort,cc.unit_price finalPrice,ROUND(dd.blQty*(100-rc.`value`)/100,3) dwt, 
ROUND(ROUND(dd.blQty*(100-rc.`value`)/100,3)*case when cc.unit_price is not null AND cc.unit_price > 100 then 100 else cc.unit_price end *0.01,2) AS rebet 
from 
contractresource cr 
LEFT JOIN contract c on cr.contract_id = c.id
LEFT JOIN item ct on ct.id = c.contract_type_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN company cp on cp.id = c.counterparty_id
LEFT JOIN company cpr on cpr.id = c.regard_counterparty_id
LEFT JOIN (select cr.counterparty_resource,pt.id,pt.shortname,sum(bdm.amount) blQty,bl.issue_date blDate from contractresource cr 
LEFT JOIN contract c on cr.contract_id = c.id
LEFT JOIN disport_declaration dd on dd.resource_id = cr.id
LEFT JOIN `port` pt on  pt.id = dd.port_id
LEFT JOIN bl_disport_mapping bdm on bdm.dd_id = dd.id
LEFT JOIN ladingbill bl on bl.id = bdm.bl_id
WHERE bl.id is not null and cr.counterparty_resource is not null AND c.status_id in (1,3,4,5,6,7,14,15,17,18) 
GROUP BY cr.counterparty_resource,pt.id) dd on dd.counterparty_resource = cr.id
LEFT JOIN contract_cost cc on cc.contractresource_id = cr.id AND cc.detail like CONCAT('%',TRIM(dd.shortname),'%') AND cc.cost_status in ('129','374') AND cc.cost_type = 144
LEFT JOIN resource_component rc on rc.contractresource_id = cr.id AND rc.component_value_stage like '%Load%' AND rc.component_id = 9
WHERE cpr.company_name = 'FMG' AND c.status_id in (1,3,4,5,6,7,14,15,17,18) 