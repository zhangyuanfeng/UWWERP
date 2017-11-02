SELECT
	contractresource.id,
contractall.role_id,
	contractresource.resource_ref,
	contractall.ship_name,
	contractall.company_code AS 'Regard_As',
	bls.issue_weight AS 'BL_Weight',
	CASE
WHEN dmt.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	bls.issue_weight * (1 - dmt.h2o / 100)
ELSE
	bls.issue_weight
END AS 'BL_DMT',
 contractresource.price_short_form AS 'Buy_Price',
 (
	IFNULL(
		CASE
		WHEN final.amount IS NOT NULL THEN
			IFNULL(final.amount, 0)
		ELSE
			(
				CASE
				WHEN adj.amount IS NOT NULL THEN
					IFNULL(adj.amount, 0)
				ELSE
					IFNULL(pro.amount, 0)
				END
			)
		END,
		0
	) + IFNULL(ap.amount, 0) + IFNULL(p.amount, 0) + IFNULL(s.amount, 0) + IFNULL(sio2.amount, 0) + IFNULL(h2o.amount, 0) + IFNULL(al.amount, 0) + IFNULL(lump.amount, 0) + IFNULL(ni.amount, 0) + IFNULL(size.amount, 0) + IFNULL(fe.amount, 0)
) AS 'ImportAmount',
 mtd.mtd AS 'Buy_Price_Final', crf.pro_unit_price 'Buy_Price_Pro',crf.market_price 'Market_Price',crf.market_amount 'Market_Amount'
FROM
	contractresource /*上家、船名*/
LEFT JOIN (
	SELECT
		contract.id,
		contract.role_id,
		company.company_code,
		shipcse.ship_name,
		contract.status_id
	FROM
		contract
	LEFT JOIN company ON company.id = contract.regard_counterparty_id
	LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contract_id
			),
			ship.`name` AS 'ship_name'
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
		ORDER BY
			contract_shipment_event.contract_id
	) AS shipcse ON contract.id = shipcse.contract_id
) contractall ON contractall.id = contractresource.contract_id /*提单*/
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
				rc.component_id = 9
			ORDER BY
				rch.update_date DESC
		) t
	GROUP BY
		t.contractresource_id
) dmt ON dmt.contractresource_id = contractresource.id /*首款费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		SUM(cc.amount) AS 'amount'
	FROM
		contract_cost cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 29
	GROUP BY
		cc.contractresource_id
) pro ON pro.contractresource_id = contractresource.id /*二次费用*/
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
) adj ON adj.contractresource_id = contractresource.id /*尾款费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		SUM(cc.amount) AS 'amount'
	FROM
		contract_cost cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 144
	GROUP BY
		cc.contractresource_id
) final ON final.contractresource_id = contractresource.id /*定金费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 252
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) ap ON ap.contractresource_id = contractresource.id /*水分调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 294
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) h2o ON h2o.contractresource_id = contractresource.id /*磷调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 286
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) p ON p.contractresource_id = contractresource.id /*硫调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 292
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) s ON s.contractresource_id = contractresource.id /*硅调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 293
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) sio2 ON sio2.contractresource_id = contractresource.id /*铝调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 296
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) al ON al.contractresource_id = contractresource.id /*块矿溢价费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 297
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) lump ON lump.contractresource_id = contractresource.id /*镍调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 298
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) ni ON ni.contractresource_id = contractresource.id /*Size调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 301
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) size ON size.contractresource_id = contractresource.id /*铁调整费用*/
LEFT JOIN (
	SELECT
		cc.contractresource_id,
		cc.amount AS 'amount'
	FROM
		(
			SELECT
				*
			FROM
				contract_cost
			ORDER BY
				contract_cost.create_time DESC
		) cc
	WHERE
		cc.cost_status != 131
	AND cc.cost_type = 304
	GROUP BY
		cc.contractresource_id
	ORDER BY
		cc.create_time DESC
) fe ON fe.contractresource_id = contractresource.id /*MTD*/
LEFT JOIN (
	SELECT
		contract_resource_forcast.contract_resource_id,
		CASE
	WHEN contract_resource_forcast.has_qp = 0
	OR (
		contract_resource_forcast.has_qp = 1
		AND NOW() > contract_resource_forcast.qp_end_time
	) THEN
		contract_resource_forcast.pricecenter_mtd
	END AS 'mtd'
	FROM
		contract_resource_forcast
	ORDER BY
		contract_resource_forcast.pricecenter_mtd
) mtd ON mtd.contract_resource_id = contractresource.id /*sell to buy*/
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
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = contractresource.id
WHERE
contractall.role_id = 1 AND
contractall.status_id not in (7,8,9,10,11,12,13)