select c.contract_id AS 'CONTRACTREF',
				ccr.resource_ref AS 'RESOURCEREF',
				cm.company_code AS 'COMPANYNAME',com.cn_name AS 'COMMODITYNAME',
    CASE
	WHEN bls.issue_date IS NOT NULL THEN
		bls.issue_weight
	ELSE
		cr.quantity END AS 'QTY',
 shipcse.ship_name AS 'VESSEL_NAME',
 crf.pro_unit_price AS 'PROPRICE',
 crf.pro_price AS 'PROAMOUNT',
 c.payment_due_date AS 'PAYMENTDUE'
from 
contractresource cr
LEFT JOIN contractresource ccr on cr.counterparty_resource = ccr.id 
LEFT JOIN contract c on cr.contract_id = c.id 
LEFT JOIN contract_status cs on c.status_id = cs.id 
LEFT JOIN company cm on cm.id = c.counterparty_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN (
    SELECT
        issue_date,
        SUM(weight) AS issue_weight,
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
        SELECT DISTINCT
            (
                contract_shipment_event.contract_id
            ),
            ship.`name` AS 'ship_name',
            ship.parameters AS 'ship_parameters',
            ship.dwt
        FROM
            contract_shipment_event
        INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
        WHERE
            contract_shipment_event.event_id = 170
        ORDER BY
            contract_shipment_event.contract_id
    ) AS shipcse ON c.id = shipcse.contract_id
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = cr.id
where 
c.role_id = 2 and
cs.active_resource_flag = 2 and 
(c.payment_term_id = 12 or c.payment_term_id = 277) and 
cr.id not in (SELECT resource_id FROM lc_resource_mapping lcr 
LEFT JOIN letterofcredit lcs ON lcr.lc_id = lcs.id 
WHERE lcs.status_id in (121,122,254,378)
) 