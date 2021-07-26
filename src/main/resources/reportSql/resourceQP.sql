select DISTINCT ct.team_name as profit_center,case when ccr.resource_ref is not null then  ccr.resource_ref  else cr.resource_ref end resource_ref,
case when c.role_id = 1 then 'Buy' else 'Sell' end role, cr.ship ,cp.company_name,rcp.company_name_cn, com.cn_name, com.description,
cr.price_short_form,crf.qp_event_date,
CASE WHEN crf.qp_start_time IS NOT NULL THEN crf.qp_start_time ELSE cr.qp_month END qp_start_time,
CASE WHEN crf.qp_end_time IS NOT NULL THEN crf.qp_end_time ELSE DATE_ADD(cr.qp_month,interval 1 month) END qp_end_time,
case when crf.qp_event_date is null then 'NO' ELSE
case when crf.qp_event_date <= NOW() then 'NO' else 'YES' end END est,bls.issue_date,IFNULL(bls.issue_weight,cr.quantity) weight,shipevent.eventTime nor,
CASE WHEN crf.qp_start_time IS NOT NULL THEN DATE_FORMAT(crf.qp_start_time, '%Y-%m') ELSE DATE_FORMAT(cr.qp_month, '%Y-%m') END qpMonth,
sccr.price_short_form sellPrice,scp.company_code sellcp, sccr.quantity sellAmt
from contractresource cr 
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN contractresource sccr on sccr.counterparty_resource = cr.id
LEFT JOIN contract sc on sc.id = sccr.contract_id
LEFT JOIN company scp on scp.id = sc.regard_counterparty_id
LEFT JOIN contract c on c.id = cr.contract_id
LEFT JOIN company cp on cp.id = c.counterparty_id
LEFT JOIN company rcp on rcp.id = c.regard_counterparty_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN company_team ct on ct.id = c.profit_center_id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id 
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
LEFT JOIN (
	SELECT
		t.contractresource_id,
		max(item.description) AS eventName,
		max(event_time) AS eventTime
	FROM
		contract_shipment_event
	LEFT JOIN (
		SELECT
			contractresource_id,
			max(event_time) AS eventTime
		FROM
			contract_shipment_event
		WHERE
			event_id = 224
		GROUP BY
			contractresource_id
	) t ON t.contractresource_id = contract_shipment_event.contractresource_id
	LEFT JOIN item ON item.id = contract_shipment_event.subevent_type
	WHERE
		contract_shipment_event.event_time = t.eventTime
	AND contract_shipment_event.event_id = 224
	GROUP BY
		t.contractresource_id
) shipevent ON cr.id = shipevent.contractresource_id
where c.status_id in (1,2,3,4,5,6,7,11,14,15,17,18)