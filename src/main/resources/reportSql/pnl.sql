SELECT distinct  contractresource.id,
	contractall.role_id,
	contractresource.resource_ref,
	contractresource.ship 'ship_name',
CASE WHEN contractresource.laycan_start_date IS NOT NULL THEN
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
END AS 'laycan',
	contractall.company_code AS 'Regard_As',
	contractall.cost_center_name AS 'COST_CONTER',
	bls.issue_weight AS 'BL_Weight',
	bls.issue_date AS 'BL_DATE',
	contractresource.price_unit AS 'UNIT',
IFNULL(dmt.h2o,dmt_contract.h2o) 'Moisture',
CASE
WHEN dmt.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - dmt.h2o / 100)
WHEN dmt_contract.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - dmt_contract.h2o / 100)
ELSE	bls.issue_weight
END AS 'BL_DMT',
 contractresource.price_short_form AS 'Buy_Price',
CASE WHEN final.amount is not null THEN 
IFNULL(final.amount, 0) + IFNULL(resetInv2.offsetamount,0)
 ELSE null END AS 'ImportAmount',
crf.pricecenter_mtd AS 'BuyMTD',
crf.final_unit_price AS 'BuyForcast',
crf.qp_start_time AS 'BuyQPStart',
crf.qp_end_time AS 'BuyQPEnd',
crf.final_unit_price AS 'Buy_Price_Final', 
ROUND(crf.final_unit_price * CASE
WHEN dmt.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - dmt.h2o / 100)
WHEN dmt_contract.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - dmt_contract.h2o / 100)
ELSE	bls.issue_weight END,2)  AS 'ImportAmount_Forcast',
crf.pricecenter_final 'BuyFinal',
crf.freight_unit_price+crf.commission_unit_price 'BuyFreight',
ROUND(CASE WHEN crf.pricecenter_mtd > 30 THEN crf.pricecenter_mtd ELSE crf.final_unit_price END +IFNULL(crf.freight_unit_price,0),2)*usd.rate*1.13/100 as 'RMB',
sell.Sell_To,sell.has_qp,
sell.Sell_Price,
sell.Sell_Weight,
sell.ExportAmount,
CASE
WHEN  t2.`value` is not NULL
THEN t2.`value`
ELSE t1.`value`
END  AS 'FE',
sell.qp_start_time 'SellQPStart',sell.qp_end_time 'SellQPEnd',sell.final_unit_price + sell.commission_unit_price 'SellForcast',sell.pricecenter_mtd + sell.commission_unit_price 'SellMTD',
ROUND(sell.final_unit_price * CASE
WHEN dmt.h2o IS NOT NULL
AND sell.Sell_Weight IS NOT NULL THEN
	sell.Sell_Weight * (1 - dmt.h2o / 100)
WHEN dmt_contract.h2o IS NOT NULL
AND sell.Sell_Weight IS NOT NULL THEN
	sell.Sell_Weight * (1 - dmt_contract.h2o / 100)
ELSE	sell.Sell_Weight END,2) 'ExportAmount_Forcast',
sell.pricecenter_final 'SellFinal',
cm.cn_name 'CommodityName',
cm.description 'CommodityDescription',
lm.`value` 'LoadMoisture', cs.status_name 'Contract_Status', buyinco.`name` 'Buy_Incoterm', sell.Sell_Incoterm , crf.freight_unit_price
FROM
	contractresource /*上家、船名*/
LEFT JOIN commodity cm ON cm.id = contractresource.commodity_id
LEFT JOIN item buyinco ON buyinco.id = contractresource.incoterms_id
LEFT JOIN (select max(middle_rate) as rate from rmb_usd where date in (select max(date) from rmb_usd)) usd ON 1 = 1
LEFT JOIN (
	SELECT
		contract.*,
		company.company_code,
		company_team.team_name AS 'cost_center_name'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
WHERE contract.profit_center_id != 41 and contract.profit_center_id != 42
) contractall ON contractall.id = contractresource.contract_id 
/*提单*/
LEFT JOIN (
	SELECT
		SUM(weight) AS issue_weight,
		ladingbill.issue_date AS issue_date,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id /*DMT*/
LEFT JOIN (
	SELECT
		t.contractresource_id,
		t.`value` AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`,
				rch.update_date
			FROM
				resource_component rc
			INNER JOIN resource_component_history rch ON rc.id = rch.resource_component_id
			WHERE
				rc.component_id = 9 and rc.bl_id is not null and rc.event_id is null and rc.dd_id is null
			ORDER BY
				rch.update_date DESC
		) t
	GROUP BY
		t.contractresource_id
) dmt ON dmt.contractresource_id = contractresource.id /*首款费用*/
LEFT JOIN (
	SELECT
		t.contractresource_id,
		t.`value` AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`,
				rch.update_date
			FROM
				resource_component rc
			INNER JOIN resource_component_history rch ON rc.id = rch.resource_component_id
			WHERE
				rc.component_id = 9 and rc.bl_id is null and rc.event_id is not null and rc.dd_id is null
			ORDER BY
				rch.update_date DESC
		) t
	GROUP BY
		t.contractresource_id
) dmt_contract ON dmt_contract.contractresource_id = contractresource.id /*首款费用*/
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		rc.`value` 
	FROM
		resource_component rc
	WHERE rc.component_id = 9 AND rc.component_value_stage LIKE '%|Load|%'
	GROUP BY rc.contractresource_id
) lm ON lm.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount'
	FROM
		(
		SELECT
				final1.contractresource_id,
				CASE WHEN final1.payment_role=192 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount' from
		(
		select distinct contract_invoice.amount, contract_invoice.payment_role,
			contract_cost.contractresource_id,contract_invoice.id
		FROM contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			invoice_status_id IN (62, 63, 64, 152, 153) 
		) final1
		WHERE final1.contractresource_id IS NOT NULL )final2
		GROUP BY 		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.buy_id AS 'buy_id',
		contractall.company_code AS 'Sell_To',
		cr.price_short_form AS 'Sell_Price',
		bls.issue_weight AS 'Sell_Weight', sellinco.name 'Sell_Incoterm',
		IFNULL(final.amount, 0) AS 'ExportAmount',crf.has_qp,contractall.contract_date Sell_Date,
		crf.qp_start_time,crf.qp_end_time,crf.final_unit_price,crf.commission_unit_price,crf.pricecenter_mtd,crf.final_price,crf.pricecenter_final
	FROM
	(
			SELECT
				cr.id AS 'id',
				contractresource.id AS 'buy_id',
				cr.price_short_form,
				contractresource.resource_ref AS 'resource_ref',
				cr.contract_id,cr.incoterms_id
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*下家*/
	LEFT JOIN item sellinco on sellinco.id = cr.incoterms_id
	LEFT JOIN (
		SELECT
			contract.id,
			contract.role_id,
			contract.contract_date,
			contract.status_id,
			company.company_code
		FROM
			contract
		LEFT JOIN company ON company.id = contract.regard_counterparty_id
	) contractall ON contractall.id = cr.contract_id 
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount'
	FROM
		(
		SELECT 
				final1.contractresource_id,
				CASE WHEN final1.payment_role=191 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount' from
		(
		select distinct contract_invoice.amount, contract_invoice.payment_role,
			contract_cost.contractresource_id,contract_invoice.id
		FROM contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			invoice_status_id IN (62, 63, 64, 152, 153) 
		) final1
		WHERE
			final1.contractresource_id IS NOT NULL 
	)final2 group by final2.contractresource_id
) final ON final.contractresource_id = cr.id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id
LEFT JOIN (
	SELECT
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
WHERE
contractall.role_id = 2 AND
contractall.status_id not in ( 8,9,10,11,12,13)) sell on sell.buy_id = contractresource.id
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = contractresource.id
LEFT JOIN (SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            WHERE
                rc.component_id IN (2)
		and rc.component_value_stage like '%Contract%'
            GROUP BY
                contractresource.id
        ) s1 ) t1 on t1.contractresource_id = contractresource.id
LEFT JOIN (SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            WHERE
                rc.component_id IN (2)
		and rc.component_value_stage like '%Load%'
            GROUP BY
                contractresource.id
        ) s2 ) t2 on t2.contractresource_id = contractresource.id
LEFT JOIN (select resetInv.contractresource_id, SUM(resetInv.offsetAmout) AS 'offsetamount' from (
		select distinct contract_cost.contractresource_id, co.id, CASE WHEN co.payment_role=192 THEN 0-cio.amount
		ELSE cio.amount END AS 'offsetAmout'
		FROM contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		LEFT JOIN contract_invoice_offset cio on cio.invoice_id = contract_invoice.id 
		LEFT JOIN contract_invoice co on co.id = cio.link_invoice_id
		WHERE
		contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) AND co.contract_id != contract_invoice.contract_id GROUP BY contractresource_id,co.id) 
resetInv group by resetInv.contractresource_id) 
resetInv2 on resetInv2.contractresource_id = contractresource.id
LEFT JOIN contract_status cs on cs.id =  contractall.status_id
WHERE
contractall.role_id = 1 AND
contractall.status_id not in (8,9,10,11,12,13,24,25) 