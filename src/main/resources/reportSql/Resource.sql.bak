SELECT DISTINCT
    contractresource.id AS 'ID',cpidTocsid.ci AS 'SELLID',
		contractall.contract_id,
    contractall.cost_center_name AS 'COST_CONTER',
    contractall.counterparty_name AS 'SELLER',
    contractresource.resource_ref AS 'SCTRREF',
    commodity.cn_name AS 'GRADE',
    CONCAT(shipevent.eventName,shipevent.eventTime) AS 'VESSELMOV',
    commodity.description AS 'COMGROUP',
    CASE
	WHEN bls.issue_date IS NOT NULL THEN
		bls.issue_weight
	ELSE
		contractresource.quantity
	END AS 'IMPORT_QTY',
    contractall.ship_name AS 'VESSEL_NAME',
    contractall.dwt AS 'DWT',
    bls.issue_date AS 'ISSUE_DATE',
    contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
    FORMAT(
        adjustment_payment.amount / bls.issue_weight,
        2
    ) AS 'BUY_Adjustment_Unit_Price',
	CASE
	WHEN import_lc.id is not null AND contractall.payment_term_id in ('12','277')
	THEN 'Issued'
	WHEN import_lc.id is null AND contractall.payment_term_id in ('12','277')
	THEN 'UnIssue'
	WHEN import_pay.id is not null AND contractall.payment_term_id in ('11')
	THEN 'Payed'
	WHEN import_pay.id is null AND contractall.payment_term_id in ('11')
	THEN 'UnPay'
	END AS IMPORT_LC,
	CASE
	WHEN cpidTocsid.id is NULL
	THEN 'UnSold'
	WHEN export_lc.id is not null AND cpidTocsid.payment_term_id in ('12','277')
	THEN 'Issued'
	WHEN export_lc.id is null AND cpidTocsid.payment_term_id in ('12','277')
	THEN 'UnIssue'
	WHEN export_pay.id is not null AND cpidTocsid.payment_term_id in ('11')
	THEN 'Payed'
	WHEN export_pay.id is null AND cpidTocsid.payment_term_id in ('11')
	THEN 'UnPay'
	END AS EXPORT_LC,
	CASE
	WHEN contractresource.laycan_start_date IS NOT NULL THEN
		TRIM(
			CONCAT(
				DATE_FORMAT(
					contractresource.laycan_start_date,
					'%y%m%d'
				),
				'-',
				DATE_FORMAT(
					contractresource.laycan_end_date,
					'%y%m%d'
				)
			)
		)
	ELSE
		TRIM(
			DATE_FORMAT(
				contractresource.latest_shipment_date,
				'%y%m%d'
			)
		)
	END AS 'SELL_Laycan_Date',
contractall.ImpCrt_Status,
cpidTocsid.ExpCrt_Status,ciq.ciq_fe,ciq.ciq_s,ciq.ciq_h2o,ciq.ciq_p,ciq.ciq_al,ciq.ciq_si
FROM
    contractresource
INNER JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        company_team.team_name AS 'cost_center_name',
        shipcse.ship_name AS 'ship_name',
        contract_status.status_name AS 'ImpCrt_Status',
        shipcse.dwt
    FROM
        contract
    LEFT JOIN company ON company.id = contract.regard_counterparty_id
    LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN contract_status ON contract_status.id=contract.status_id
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
    ) AS shipcse ON contract.id = shipcse.contract_id
    WHERE
        contract.role_id = 1 AND contract_status.active_resource_flag>0
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN contract crt ON crt.id = contractresource.contract_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (select id,'1' as LC_STATUS
from contractresource as import_res WHERE
EXISTS (
select * from lc_resource_mapping as import_lc_map
LEFT JOIN letterofcredit importLC ON importLC.id = import_lc_map.lc_id
WHERE importLC.status_id IN (121,122,149,150,254,376,378) AND import_lc_map.resource_id = import_res.id)
) AS import_lc ON import_lc.id = contractresource.id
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
) bls ON bls.resource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        (contract_cost.cost_status = 129 or contract_cost.cost_status = 374 )
    AND contract_cost.cost_type = 142
    GROUP BY
        contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                contract.id,
								contract.contract_id,
								contract.counterparty_id,
                contract.operation_user_id,
								contract.payment_term_id,
								contract.profit_center_id,
                contractresource.id AS ci,
                contractresource.counterparty_resource,
                contract.regard_counterparty_id,
                company.company_name AS username,
                contractresource.price_short_form AS buyPSF,
								contract_status.status_name AS 'ExpCrt_Status'
            FROM
                contract
            INNER JOIN contractresource ON contractresource.contract_id = contract.id
            LEFT JOIN company ON company.id = contract.regard_counterparty_id
            LEFT JOIN contract_status ON contract_status.id=contract.status_id
            WHERE
                contract.role_id = 2 AND contract_status.active_resource_flag>0 
            AND contractresource.counterparty_resource IS NOT NULL
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract.id,
                        contractresource.id AS ci,
                        contractresource.counterparty_resource,
                        contract.regard_counterparty_id,
                        company.company_name AS username,
                        contractresource.price_short_form AS buyPSF
                    FROM
                        contract
                    INNER JOIN contractresource ON contractresource.contract_id = contract.id
                    LEFT JOIN company ON company.id = contract.regard_counterparty_id
                    WHERE
                        contract.role_id = 2
                    AND contractresource.counterparty_resource IS NOT NULL
                ) t2
            WHERE
                t2.counterparty_resource = t1.ci
        )
) cpidTocsid ON cpidTocsid.counterparty_resource = contractresource.id and cpidTocsid.counterparty_resource is not null
LEFT JOIN (select id,'1' as LC_STATUS
from contractresource as export_res WHERE
EXISTS (
select * from lc_resource_mapping as export_lc_map
LEFT JOIN letterofcredit exportLC ON exportLC.id = export_lc_map.lc_id
WHERE exportLC.status_id IN (121,122,149,150,254,376,378) AND export_lc_map.resource_id = export_res.id)
) AS export_lc ON export_lc.id = cpidTocsid.ci
LEFT JOIN (SELECT t.contractresource_id,max(item.`name`) as eventName,max(event_time)  as eventTime FROM
contract_shipment_event 
LEFT JOIN ( select contractresource_id, max(event_time) as eventTime from 
contract_shipment_event 
where event_id = 224 
GROUP BY contractresource_id) t ON t.contractresource_id = contract_shipment_event.contractresource_id
LEFT JOIN item ON item.id = contract_shipment_event.subevent_type
WHERE contract_shipment_event.event_time = t.eventTime 
AND contract_shipment_event.event_id = 224
GROUP BY t.contractresource_id
) shipevent on contractresource.id = shipevent.contractresource_id
LEFT JOIN (select cr.id,'1' as payed from contractresource cr where EXISTS ( 
select * from contract_cost ccd
LEFT JOIN contract_invoice_detail cid on ccd.id = cid.cost_id
LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = cid.invoice_id
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
WHERE cp.payment_status = 38 and ccd.contractresource_id = cr.id 
and ccd.cost_type = 29 )) as import_pay on import_pay.id = contractresource.id
LEFT JOIN (select cr.id,'1' as payed from contractresource cr where EXISTS ( 
select * from contract_cost ccd
LEFT JOIN contract_invoice_detail cid on ccd.id = cid.cost_id
LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = cid.invoice_id
LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
WHERE cp.payment_status = 38 and ccd.contractresource_id = cr.id 
and ccd.cost_type = 29 )) as export_pay on export_pay.id = cpidTocsid.ci 
LEFT JOIN (select brm.resource_id,'Decleared' info from bl_disport_mapping bdm
LEFT JOIN bl_resource_mapping brm on bdm.bl_id = brm.bl_id
GROUP BY  brm.resource_id ) ddinfo ON ddinfo.resource_id = cpidTocsid.ci
LEFT JOIN (
SELECT
	rc.contractresource_id,
	round(
		AVG(
			CASE
			WHEN rc.component_id = 2 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_fe',
	round(
		AVG(
			CASE
			WHEN rc.component_id = 3 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_s',
	round(
		AVG(
			CASE
			WHEN rc.component_id = 9 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_h2o',
	round(
		AVG(
			CASE
			WHEN rc.component_id = 10 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_p',
	round(
		AVG(
			CASE
			WHEN rc.component_id = 11 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_al',
	round(
		AVG(
			CASE
			WHEN rc.component_id = 12 THEN
				rc.`value`
			END
		),
		2
	) AS 'ciq_si'
FROM
	resource_component rc
WHERE
	rc.component_value_stage LIKE '%|DISPORT|%'
AND rc.component_id IN (2, 3, 9, 10, 11, 12)
GROUP BY
	rc.contractresource_id
) ciq ON ciq.contractresource_id=contractresource.id
