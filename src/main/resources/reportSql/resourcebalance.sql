select id,profit_center,contract_id,resource_ref,role,ship,company_name,company_name_cn,cn_name,description,issue_date,weight,price_short_form,qp_start_time,qp_end_time,Outstanding,
payAmount,comments
 from
(select cr.id,ct.team_name as profit_center,c.contract_id,case when ccr.resource_ref is not null then  ccr.resource_ref  else cr.resource_ref end resource_ref,
case when c.role_id = 1 then 'Buy' else 'Sell' end role, cr.ship ,cp.company_name,rcp.company_name_cn, com.cn_name, com.description,
bls.issue_date,IFNULL(bls.issue_weight,cr.quantity) weight,
cr.price_short_form,crf.qp_start_time,crf.qp_end_time,
CASE WHEN pa.amount is not null then pa.amount - IFNULL(pa.pamount,0) else 
CASE WHEN fa.amount is not null then fa.amount - IFNULL(fa.pamount,0) else
ROUND((
	(
		CASE
		WHEN crf.pricecenter_final > 30 THEN
			crf.pricecenter_final
		WHEN crf.pricecenter_mtd > 30 THEN
			crf.pricecenter_mtd
		ELSE
			crf.current_mtd
		END - CASE
		WHEN crf.pricecenter_pro > 30 THEN 
			crf.pricecenter_pro else crf.current_mtd end
	) * (
		IFNULL(bls.issue_weight,cr.quantity) * (1 - IFNULL(h2o.h2o,h2oc.h2o) / 100)
	)
),2)*(case when c.role_id = 1 then -1 else 1 end ) end end AS 'Outstanding', CASE WHEN pa.pamount is not null then pa.pamount else fa.pamount end payAmount,rc.key_comment comments
from contractresource cr 
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN report_comment rc on rc.report_name = 'Resource Balance Report' AND rc.key_name = cr.id 
LEFT JOIN contract c on c.id = cr.contract_id
LEFT JOIN company cp on cp.id = c.counterparty_id
LEFT JOIN company rcp on rcp.id = c.regard_counterparty_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN company_team ct on ct.id = c.profit_center_id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id 
LEFT JOIN (
	SELECT
		t.contractresource_id,
		t.`value` AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like '%|Load|%')
		) t
	GROUP BY
		t.contractresource_id
) h2o ON h2o.contractresource_id = cr.id
LEFT JOIN (
	SELECT
		t.contractresource_id,
		t.`value` AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like 'Contract Value')
		) t
	GROUP BY
		t.contractresource_id
) h2oc ON h2oc.contractresource_id = cr.id
LEFT JOIN (
	SELECT
		issue_date,
		SUM(ladingbill.weight) issue_weight,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = cr.id
LEFT JOIN (SELECT ci.id, cc.contractresource_id,ci.amount*case when ci.payment_role = 192 then 1 else -1 end amount,cp.pamount*case when ci.payment_role = 192 then 1 else -1 end pamount
FROM
contract_invoice ci 
LEFT JOIN (SELECT cc.contractresource_id,ci.id FROM contract_invoice ci 
LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
LEFT JOIN contract_cost cc on cc.id = cid.cost_id 
GROUP BY ci.id ) cc on ci.id = cc.id
LEFT JOIN (
select ci.id,sum(cpd.amount) pamount from contract_invoice ci 
LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = ci.id 
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id 
WHERE cp.payment_status in (38,246)
group by ci.id
) cp on cp.id = cc.id
WHERE
ci.invoice_type_id = 155 AND ci.invoice_status_id IN (63, 64, 152, 153) group by contractresource_id ) pa on pa.contractresource_id = cr.id 
LEFT JOIN (SELECT ci.id, cc.contractresource_id,ci.amount*case when ci.payment_role = 192 then 1 else -1 end amount,cp.pamount*case when ci.payment_role = 192 then 1 else -1 end pamount
FROM
contract_invoice ci 
LEFT JOIN (SELECT cc.contractresource_id,ci.id FROM contract_invoice ci 
LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
LEFT JOIN contract_cost cc on cc.id = cid.cost_id 
GROUP BY ci.id ) cc on ci.id = cc.id
LEFT JOIN (
select ci.id,sum(cpd.amount) pamount from contract_invoice ci 
LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = ci.id 
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id 
WHERE cp.payment_status in (38,246)
group by ci.id
) cp on cp.id = cc.id
WHERE
ci.invoice_type_id = 156 AND ci.invoice_status_id IN (63, 64, 152, 153) group by contractresource_id ) fa on fa.contractresource_id = cr.id 
where c.status_id in (1,2,3,4,5,6,14,15,17,18) and crf.qp_start_time >= STR_TO_DATE('20190801','%Y%m%d') 
and c.profit_center_id not in (27,39) and c.counterparty_id not in (2,409,2332,2202,2257)
) resource where Outstanding != 0 or Outstanding is null