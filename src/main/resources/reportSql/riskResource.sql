SELECT DISTINCT
    contractall.contract_id AS 'ContractId',
    contractall.cost_center_name AS 'Department',
    contractall.counterparty_name AS 'Buy',
    contractresource.resource_ref AS 'ResourceRef',
    commodity.cn_name AS 'ResourceName',
    contractresource.price_short_form AS 'BuyPriceForm',
    contractall.ship_name AS 'VESSEL_NAME',
     CASE
	WHEN bls.issue_date IS NOT NULL THEN
		bls.issue_weight
	ELSE
		contractresource.quantity
    END AS 'IMPORT_QTY',
    CONCAT(shipevent.eventName,shipevent.eventTime) AS 'VesselMov',
    commodity.description AS 'ResourceGrp',
	CASE WHEN adjustment_payment.pricecenter_final > 10 THEN adjustment_payment.pricecenter_final
	WHEN adjustment_payment.final_unit_price > 10 THEN adjustment_payment.final_unit_price ELSE adjustment_payment.pro_unit_price END AS 'BuyPrice',
	adjustment_payment.market_amount AS 'MktPrice',
	CASE
	WHEN sell.LC_STATUS is NULL
	THEN 'UnSold' ELSE sell.LC_STATUS
	END AS 'SellLC',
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
	END AS 'Laycan_Date',
sell.sellPrice AS 'SellPrice',
sell.sellPriceForm AS 'SellPriceForm',
sell.sellName AS 'Sell',
	CASE
	WHEN bls.issue_date IS NOT NULL AND sell.qty IS NOT NULL THEN
		bls.issue_weight - sell.qty
	WHEN bls.issue_date IS NOT NULL AND sell.qty IS NULL THEN
  bls.issue_weight 
	WHEN sell.qty IS NOT NULL THEN
		contractresource.quantity - sell.qty
	ELSE contractresource.quantity
	END AS'SellQty' , disport.DISPORT AS 'Disport'
FROM
    contractresource
INNER JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        company_team.team_name AS 'cost_center_name',
        shipcse.ship_name AS 'ship_name'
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
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id 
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
LEFT JOIN contract_resource_forcast adjustment_payment ON adjustment_payment.contract_resource_id = contractresource.id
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
LEFT JOIN (  SELECT
        t1.counterparty_resource,
				SUM(t1.quantity) AS qty,
				GROUP_CONCAT(t1.username SEPARATOR '\/') AS sellName,
				GROUP_CONCAT(t1.buyPSF SEPARATOR '\/') AS sellPriceForm,
				GROUP_CONCAT(t1.PRICE SEPARATOR '\/') AS sellPrice,
				GROUP_CONCAT(t1.LC_STATUS SEPARATOR '\/') AS LC_STATUS
    FROM
        (
            SELECT
                contractresource.id AS ci,
								CASE WHEN bls.issue_date IS NOT NULL THEN
									bls.issue_weight
								ELSE
									contractresource.quantity
								END AS quantity,
                contractresource.counterparty_resource,
                company.company_name AS username,
                contractresource.price_short_form AS buyPSF,
								CASE WHEN crf.pricecenter_final > 10 THEN crf.pricecenter_final
								WHEN crf.final_unit_price > 10 THEN crf.final_unit_price ELSE crf.pro_unit_price END AS 'PRICE',
								CASE WHEN export_lc.id is not null AND contract.payment_term_id in ('12','277')
								THEN 'Issued'
								WHEN export_lc.id is null AND contract.payment_term_id in ('12','277')
								THEN 'UnIssue'
								WHEN export_pay.id is not null AND contract.payment_term_id in ('11')
								THEN 'Payed'
								WHEN export_pay.id is null AND contract.payment_term_id in ('11')
								THEN 'UnPay' END AS 'LC_STATUS'
            FROM
                contractresource
            LEFT JOIN contract ON contractresource.contract_id = contract.id
            LEFT JOIN company ON company.id = contract.regard_counterparty_id
            LEFT JOIN contract_status ON contract_status.id=contract.status_id
						LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id 
						LEFT JOIN (select id,'1' as LC_STATUS
						from contractresource as export_res WHERE
						EXISTS (
						select * from lc_resource_mapping as export_lc_map
						LEFT JOIN letterofcredit exportLC ON exportLC.id = export_lc_map.lc_id
						WHERE exportLC.status_id IN (121,122,149,150,254,376,378) AND export_lc_map.resource_id = export_res.id)
						) AS export_lc ON export_lc.id = contractresource.id
						LEFT JOIN (select cr.id,'1' as payed from contractresource cr where EXISTS ( 
						select * from contract_cost ccd
						LEFT JOIN contract_invoice_detail cid on ccd.id = cid.cost_id
						LEFT JOIN contract_payment_detail cpd on cpd.contract_invoice_id = cid.invoice_id
						LEFT JOIN contract_payment cp on cp.id = cpd.payment_id
						WHERE cp.payment_status = 38 and ccd.contractresource_id = cr.id 
						and ccd.cost_type = 29 )) as export_pay on export_pay.id = contractresource.id 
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
            WHERE
                contract.role_id = 2 AND contract_status.active_resource_flag > 0 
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
GROUP BY t1.counterparty_resource ) sell ON sell.counterparty_resource = contractresource.id
LEFT JOIN (SELECT
   contractresource.counterparty_resource,
   TRIM(
        GROUP_CONCAT(`port`.`name` SEPARATOR '/')
    ) AS 'DISPORT'
    FROM
        disport_declaration
    LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
    LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id
    GROUP BY
        contractresource.counterparty_resource) disport ON disport.counterparty_resource = contractresource.id 

WHERE (sell.LC_STATUS is NULL or sell.LC_STATUS like '%Un%')