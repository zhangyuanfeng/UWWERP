SELECT distinct  contractresource.id,
	contractall.role_id,
	contractall.cost_center_name AS 'COST_CONTER',
	contractresource.resource_ref,
	shipcse.ship_name,
	contractall.company_code AS 'Regard_As',
	bls.issue_weight AS 'BL_Weight',
bls.issue_date AS 'BL_DATE',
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
crf.pricecenter_mtd AS 'BuyMTD',
crf.final_unit_price AS 'BuyForcast',
crf.qp_start_time AS 'BuyQPStart',
crf.qp_end_time AS 'BuyQPEnd',
crf.final_unit_price AS 'Buy_Price_Final', 
sell.Sell_To,
sell.Sell_Price,
IFNULL(sell.Sell_Weight,0) Sell_Weight,
CASE
WHEN  t2.`value` is not NULL
THEN t2.`value`
ELSE t1.`value`
END  AS 'FE',
sell.qp_start_time 'SellQPStart',sell.qp_end_time 'SellQPEnd',sell.final_unit_price 'SellForcast',IFNULL(sell.pricecenter_mtd,0) 'SellMTD',
cm.cn_name 'CommodityName',
cm.description 'CommodityDescription',
lm.`value` 'LoadMoisture'
FROM
	contractresource /*上家、船名*/
LEFT JOIN commodity cm ON cm.id = contractresource.commodity_id
LEFT JOIN (
	SELECT
		contract.id,
		contract.role_id,
		company.company_code,
		company_team.team_name AS 'cost_center_name',
		contract.status_id
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
) contractall ON contractall.id = contractresource.contract_id 
LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contractresource_id
			),
			ship.`name` AS 'ship_name'
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
		ORDER BY
			contract_shipment_event.contractresource_id
) AS shipcse ON contractresource.id = shipcse.contractresource_id/*提单*/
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
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=192 THEN 0-pro1.amount
				ELSE pro1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 141 AND invoice_status_id IN (63, 64, 152, 153)
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 29
			GROUP BY contract_invoice.id
		) pro2
	GROUP BY
		pro2.contractresource_id
	ORDER BY
		pro2.contractresource_id
) pro ON pro.contractresource_id = contractresource.id /*二次发票*/
LEFT JOIN (
	SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pa1.payment_role=192 THEN 0-pa1.amount
				ELSE pa1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 142
			GROUP BY contract_invoice.id
		) pa2
	GROUP BY
		pa2.contractresource_id
	ORDER BY
		pa2.contractresource_id
) pa ON pa.contractresource_id = contractresource.id /*尾款发票*/
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=192 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (63, 64, 152, 153)
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 144
			GROUP BY contract_invoice.id
		) final2
	GROUP BY
		final2.contractresource_id
	ORDER BY
		final2.contractresource_id
) final ON final.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.buy_id AS 'buy_id'
	FROM
		(
			SELECT
				cr.id,
				contractresource.id AS 'buy_id'
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*二次费用*/
	LEFT JOIN (
		SELECT
			cc.contractresource_id,
			SUM(cc.amount) AS 'amount'
		FROM
			contract_cost cc
		WHERE
			cc.cost_status != 131
		AND cc.cost_type = 142
		GROUP BY
			cc.contractresource_id
	) adj ON adj.contractresource_id = cr.id
	WHERE
		adj.amount IS NOT NULL
) selltobuy ON selltobuy.buy_id = contractresource.id
LEFT JOIN (SELECT
		cr.buy_id AS 'buy_id',
		contractall.company_code AS 'Sell_To',
		cr.price_short_form AS 'Sell_Price',
		bls.issue_weight AS 'Sell_Weight',
		contractall.create_time AS 'Sell_Date',
		IFNULL(final.amount, 0)+ IFNULL(pa.amount, 0)+ IFNULL(pro.amount, 0) AS 'ExportAmount',
crf.qp_start_time,crf.qp_end_time,crf.final_unit_price,crf.pricecenter_mtd,crf.has_qp
	FROM
	(
			SELECT
				cr.id AS 'id',
				contractresource.id AS 'buy_id',
				cr.price_short_form,
				contractresource.resource_ref AS 'resource_ref',
				cr.contract_id
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*下家*/
	LEFT JOIN (
		SELECT
			contract.id,
			contract.role_id,
			contract.create_time,
			contract.status_id,
			company.company_code
		FROM
			contract
		LEFT JOIN company ON company.id = contract.regard_counterparty_id
	) contractall ON contractall.id = cr.contract_id 
LEFT JOIN (
	SELECT
		pro2.contractresource_id,
		SUM(pro2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pro1.payment_role=191 THEN 0-pro1.amount
				ELSE pro1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 141 AND invoice_status_id IN (63, 64, 152, 153)
		) pro1 ON pro1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 29
			GROUP BY contract_invoice.id
		) pro2
	GROUP BY
		pro2.contractresource_id
	ORDER BY
		pro2.contractresource_id
) pro ON pro.contractresource_id = cr.id /*二次发票*/
LEFT JOIN (
	SELECT
		pa2.contractresource_id,
		SUM(pa2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN pa1.payment_role=191 THEN 0-pa1.amount
				ELSE pa1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 142
			GROUP BY contract_invoice.id
		) pa2
	GROUP BY
		pa2.contractresource_id
	ORDER BY
		pa2.contractresource_id
) pa ON pa.contractresource_id = cr.id /*尾款发票*/
LEFT JOIN (
	SELECT
		final2.contractresource_id,
		SUM(final2.amount) AS 'amount'
	FROM
		(
			SELECT
				contract_cost.contractresource_id,
				CASE WHEN final1.payment_role=191 THEN 0-final1.amount
				ELSE final1.amount END AS 'amount'
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.amount,
				contract_invoice.update_time,
				contract_invoice.payment_role
		FROM
			contract_invoice
		LEFT JOIN company ON company.id = contract_invoice.counterparty_id
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				contract_payment.amount
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (63, 64, 152, 153)
		) final1 ON final1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 144
			GROUP BY contract_invoice.id
		) final2
	GROUP BY
		final2.contractresource_id
	ORDER BY
		final2.contractresource_id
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
contractall.status_id not in (7,8,9,10,11,12,13)) sell on sell.buy_id = contractresource.id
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
WHERE
contractall.role_id = 1 AND
contractall.status_id not in (7,8,9,10,11,12,13,24,25)
AND 
(
	(
		(MONTH(crf.qp_end_time) = MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(crf.qp_end_time) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH))
		AND 
		( sell.has_qp = 0 OR (MONTH(sell.qp_end_time) <= MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(sell.qp_end_time) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH)
			OR YEAR(sell.qp_end_time) < YEAR(CURRENT_DATE - INTERVAL 1 MONTH)))) 
		OR 
		((MONTH(sell.qp_end_time) = MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(sell.qp_end_time) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH) OR 
		(sell.has_qp = 0 AND MONTH(sell.Sell_Date) = MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(sell.Sell_Date) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH)))
		AND (crf.has_qp = 0 or (MONTH(crf.qp_end_time) <= MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(crf.qp_end_time) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH)
		OR YEAR(crf.qp_end_time) < YEAR(CURRENT_DATE - INTERVAL 1 MONTH)))) 
		OR
	 (crf.has_qp = 0 AND (sell.has_qp = 0 or sell.Sell_To is null ) AND (MONTH(bls.issue_date) = MONTH(CURRENT_DATE - INTERVAL 1 MONTH) AND YEAR(bls.issue_date) = YEAR(CURRENT_DATE - INTERVAL 1 MONTH)))
) 
-- AND sell.Sell_Weight is not null
