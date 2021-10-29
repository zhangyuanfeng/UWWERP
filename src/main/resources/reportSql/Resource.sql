SELECT DISTINCT
	contractresource.id AS 'ID',
	CASE WHEN contractresource.resource_ref LIKE 'P%' THEN SUBSTR(contractresource.resource_ref,2,4) ELSE SUBSTR(contractresource.resource_ref,3,4) END AS 'resouce_month',
	cpidTocsid.ci AS 'SELLID',
	contractall.contract_id,
	contractall.offer_confirmation_date AS 'OFFER_DATE',
	contractall.counterparty_ref AS 'CCTRREF',
	contractall.cost_center_name AS 'COST_CONTER',
	contractall.counterparty_name AS 'SELLER',
	contractresource.resource_ref AS 'SCTRREF',
	commodity.cn_name AS 'GRADE',
	CONCAT(
		shipevent.eventName,
		DATE_FORMAT(shipevent.eventTime,'%Y%m%d')
	) AS 'VESSELMOV',
	commodity.description AS 'COMGROUP',
	CASE
WHEN bls.issue_date IS NOT NULL THEN
	bls.issue_weight
ELSE
	contractresource.quantity
END AS 'IMPORT_QTY',
 contractresource.ship AS 'VESSEL_NAME',
 shipcse.IS_OLDENDORFF_SHIP,
 shipcse.dwt AS 'DWT',
 bls.issue_date AS 'ISSUE_DATE',
 contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
 FORMAT(
	adjustment_payment.amount / bls.issue_weight,
	2
) AS 'BUY_Adjustment_Unit_Price',
 CASE
WHEN import_lc.id IS NOT NULL
AND contractall.payment_term_id IN ('12', '277') THEN
	'Issued'
WHEN import_lc.id IS NULL
AND contractall.payment_term_id IN ('12', '277') THEN
	'UnIssue'
WHEN import_pay.id IS NOT NULL
AND contractall.payment_term_id IN ('11') THEN
	'Paid'
WHEN import_pay.id IS NOT NULL
AND contractall.payment_term_id IN ('529') THEN
	'DA/DP'
WHEN import_pay.id IS NULL
AND contractall.payment_term_id IN ('11') THEN
	'UnPay'
END AS IMPORT_LC,
 CASE
WHEN cpidTocsid.id IS NULL THEN
	'UnSold'
WHEN export_lc.id IS NOT NULL
AND cpidTocsid.payment_term_id IN ('12', '277') THEN
	'Issued'
WHEN export_lc.id IS NULL
AND cpidTocsid.payment_term_id IN ('12', '277') THEN
	'UnIssue'
WHEN export_pay.id IS NOT NULL
AND cpidTocsid.payment_term_id IN ('11') THEN
	'Paid'
WHEN export_pay.id IS NULL
AND cpidTocsid.payment_term_id IN ('11') THEN
	'UnPay'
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
 cpidTocsid.ExpCrt_Status,
 ciq.ciq_fe,
 ciq.ciq_s,
 ciq.ciq_h2o,
 ciq.ciq_p,
 ciq.ciq_al,
 ciq.ciq_si,
 CASE WHEN contract_resource_forcast.pricecenter_mtd > 30 THEN '1' ELSE '0' END market_data,
 ROUND(CASE WHEN contract_resource_forcast.pricecenter_mtd > 30 THEN contract_resource_forcast.pricecenter_mtd ELSE contract_resource_forcast.final_unit_price END +IFNULL(contract_resource_forcast.freight_unit_price,0),2) import_MTD,
 IFNULL(invoice_amount.amount,0) as import_amount, contractall.commission_rate AS COMMISSION_RATE,
 ROUND(CASE WHEN contract_resource_forcast.pricecenter_mtd > 30 THEN contract_resource_forcast.pricecenter_mtd ELSE contract_resource_forcast.final_unit_price END +IFNULL(contract_resource_forcast.freight_unit_price,0),2)*usd.rate*1.13/100 as rmb_import,
	ur.userid as 'import_ops',trader.userid as 'trader',contractresource.buyback,usd.rate as changeRate, fd.fd as vessel_diff, case when rmbSell.avg is not null then rmbSell.avg else case when cpidTocsid.ci is not null then '0' end end  AS RMBSell
FROM
	contractresource
LEFT JOIN (select contractresource_id,round(avg(unit_price*CASE WHEN contract_cost.payment_role = 191 THEN 1 ELSE -1 END),2) as fd from contract_cost where cost_type = 288 and cost_status != 131 and unit_price is not null GROUP BY contractresource_id) fd ON fd.contractresource_id = contractresource.id
LEFT JOIN (select max(middle_rate) as rate from rmb_usd where date in (select max(date) from rmb_usd)) usd ON 1 = 1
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
	AND contract_status.active_resource_flag > 0
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contractresource_id
			),
			ship.`name` AS 'ship_name',
			CASE WHEN sc.company_code = 'OLDENDORFF' THEN '1' ELSE '0' END AS 'IS_OLDENDORFF_SHIP', 
			ship.parameters AS 'ship_parameters',
			ship.dwt
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		INNER JOIN company sc ON sc.id = ship.owner_id
		WHERE
			contract_shipment_event.event_id = 170
		ORDER BY
			contract_shipment_event.contract_id
	) AS shipcse ON contractresource.id = shipcse.contractresource_id
LEFT JOIN `user` ur ON ur.id = contractall.operation_user_id
LEFT JOIN `user` trader ON trader.id = contractall.trader_id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN contract_resource_forcast ON contract_resource_forcast.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		id,
		'1' AS LC_STATUS
	FROM
		contractresource AS import_res
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				lc_resource_mapping AS import_lc_map
			LEFT JOIN letterofcredit importLC ON importLC.id = import_lc_map.lc_id
			WHERE
				importLC.status_id IN (
					121,
					122,
					149,
					150,
					254,
					376,
					378
				)
			AND import_lc_map.resource_id = import_res.id
		)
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
		(
			contract_cost.cost_status = 129
			OR contract_cost.cost_status = 374
		)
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
			LEFT JOIN contract_status ON contract_status.id = contract.status_id
			WHERE
				contract.role_id = 2
			AND contract.status_id not in (8,12,24,25)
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
) cpidTocsid ON cpidTocsid.counterparty_resource = contractresource.id
AND cpidTocsid.counterparty_resource IS NOT NULL
LEFT JOIN (
	SELECT
		id,
		'1' AS LC_STATUS
	FROM
		contractresource AS export_res
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				lc_resource_mapping AS export_lc_map
			LEFT JOIN letterofcredit exportLC ON exportLC.id = export_lc_map.lc_id
			WHERE
				exportLC.status_id IN (
					121,
					122,
					149,
					150,
					254,
					376,
					378
				)
			AND export_lc_map.resource_id = export_res.id
		)
) AS export_lc ON export_lc.id = cpidTocsid.ci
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
LEFT JOIN (
	SELECT
		cr.id,
		'1' AS payed
	FROM
		contractresource cr
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				contract_cost ccd
			LEFT JOIN contract_invoice_detail cid ON ccd.id = cid.cost_id
			LEFT JOIN contract_payment_detail cpd ON cpd.contract_invoice_id = cid.invoice_id
			LEFT JOIN contract_payment cp ON cp.id = cpd.payment_id
			WHERE
				cp.payment_status = 38
			AND ccd.contractresource_id = cr.id
			AND ccd.cost_type = 29
		)
) AS import_pay ON import_pay.id = contractresource.id
LEFT JOIN (
	SELECT
		cr.id,
		'1' AS payed
	FROM
		contractresource cr
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				contract_cost ccd
			LEFT JOIN contract_invoice_detail cid ON ccd.id = cid.cost_id
			LEFT JOIN contract_payment_detail cpd ON cpd.contract_invoice_id = cid.invoice_id
			LEFT JOIN contract_payment cp ON cp.id = cpd.payment_id
			WHERE
				cp.payment_status = 38
			AND ccd.contractresource_id = cr.id
			AND ccd.cost_type = 29
		)
) AS export_pay ON export_pay.id = cpidTocsid.ci
LEFT JOIN (
	SELECT
		brm.resource_id,
		'Decleared' info
	FROM
		bl_disport_mapping bdm
	LEFT JOIN bl_resource_mapping brm ON bdm.bl_id = brm.bl_id
	GROUP BY
		brm.resource_id
) ddinfo ON ddinfo.resource_id = cpidTocsid.ci
LEFT JOIN (
	SELECT
		counterparty_resource,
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
	(select component_id,`value`,case when contractresource.counterparty_resource is null then contractresource.id else contractresource.counterparty_resource end counterparty_resource from 
	resource_component rc
	LEFT JOIN contractresource on rc.contractresource_id = contractresource.id
	WHERE
		rc.component_value_stage LIKE '%|DISPORT|%'
	AND rc.component_id IN (2, 3, 9, 10, 11, 12)) rc
	GROUP BY
		counterparty_resource
) ciq ON ciq.counterparty_resource = contractresource.id
LEFT JOIN (select contractresource_id, round(sum(amount * (case when payment_role = 191 then 1 else -1 end) ),2) AS amount from
(select DISTINCT contractresource_id,ci.id, ci.amount , ci.payment_role
 from contract_invoice ci
LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
LEFT JOIN contract_cost cc on  cc.id = cid.cost_id
WHERE  ci.invoice_status_id not in (65,67)) invoice GROUP BY contractresource_id) invoice_amount ON invoice_amount.contractresource_id = contractresource.id
LEFT JOIN (select key_name,round(sum(key_value*key_amount)/sum(key_amount),2) as avg from report_comment where report_name = 'Resource Report' and key_amount > 0 group by key_name) rmbSell on rmbSell.key_name = cpidTocsid.ci
