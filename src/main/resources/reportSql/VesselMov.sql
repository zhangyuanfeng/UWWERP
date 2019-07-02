SELECT DISTINCT
	contractresource.id AS 'ID',
	SUBSTR(contractresource.resource_ref,2,4) AS 'resouce_month',
	contractall.cost_center_name AS 'COST_CONTER',
	contractall.counterparty_name AS 'SELLER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	shipevent.eventName AS 'VESSELMOV',
	DATE_FORMAT(shipevent.eventTime,'%Y%m%d') AS 'VESSELMOVDATE',
	commodity.description AS 'COMGROUP',
	contractresource.ship AS 'VESSEL_NAME',
bl.blNo AS 'BL_NO',
bl.blPlace AS 'BL_PLACE',
CASE WHEN nor.eventTime is not null THEN nor.eventTime ELSE crf.nor_date END NOR_DATE, 
CASE WHEN nor.eventTime is not null THEN '1' ELSE '0' END NOR_STATUS, '' ACTION
FROM
	contractresource
INNER JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		company_team.team_name AS 'cost_center_name',
		contract_status.status_name AS 'ImpCrt_Status'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN contract_status ON contract_status.id = contract.status_id
	WHERE
		contract.role_id = 1
	AND contract_status.active_resource_flag > 1
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN contract crt ON crt.id = contractresource.contract_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (select cr.id, CASE WHEN bl.bl_ref is not null THEN CASE WHEN locate('TBN',UPPER(GROUP_CONCAT(bl.bl_ref))) THEN 'Pending' ELSE 'Complete' END ELSE '' END blNo,
CASE WHEN bl.issued_place is not null THEN CASE WHEN locate('TBN',UPPER(GROUP_CONCAT(bl.issued_place))) THEN 'Pending' ELSE 'Complete'  END ELSE '' END blPlace
from contractresource cr 
LEFT JOIN bl_resource_mapping brm on brm.resource_id = cr.id 
LEFT JOIN ladingbill bl on bl.id = brm.bl_id GROUP BY cr.id) bl on bl.id = contractresource.id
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
) shipevent ON contractresource.id = shipevent.contractresource_id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = contractresource.id 
LEFT JOIN (	
		SELECT
			contractresource_id,
			max(event_time) AS eventTime
		FROM
			contract_shipment_event
		WHERE
			event_id = 224 and subevent_type = 211
		GROUP BY contractresource_id
	) nor ON nor.contractresource_id = contractresource.id