SELECT
	contractresource.id,
	contractresource.resource_ref,
	contractall.ship_name,
	contractall.company_code AS 'buy_counterparty',
	bls.issue_weight AS 'buy_bl_weight',
	pro.amount AS 'buy_pro_amount',
	adj.amount AS 'buy_adj_amount',
	final.amount AS 'buy_final_amount',
	ap.amount AS 'buy_ap_amount',
	p.amount AS 'buy_p_amount',
	s.amount AS 'buy_s_amount',
	sio2.amount AS 'buy_sio2_amount',
	h2o.amount AS 'buy_h2o_amount',
	al.amount AS 'buy_al_amount',
	lump.amount AS 'buy_lump_amount',
	ni.amount AS 'buy_ni_amount',
	size.amount AS 'buy_size_amount',
	fe.amount AS 'buy_fe_amount',
	(
		IFNULL(pro.amount, 0) + IFNULL(adj.amount, 0) + IFNULL(final.amount, 0) + IFNULL(ap.amount, 0) + IFNULL(p.amount, 0) + IFNULL(s.amount, 0) + IFNULL(sio2.amount, 0) + IFNULL(h2o.amount, 0) + IFNULL(al.amount, 0) + IFNULL(lump.amount, 0) + IFNULL(ni.amount, 0) + IFNULL(size.amount, 0) + IFNULL(fe.amount, 0)
	) AS 'buy_sum',
	selltobuy.*
FROM
	contractresource /*上下家、船名*/
LEFT JOIN (
	SELECT
		contract.id,
		contract.role_id,
		company.company_code,
		shipcse.ship_name
	FROM
		contract
	LEFT JOIN company ON company.id = contract.counterparty_id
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
) bls ON bls.resource_id = contractresource.id /*首款费用*/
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
) ap ON ap.contractresource_id = contractresource.id /*磷调整费用*/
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
) sio2 ON sio2.contractresource_id = contractresource.id /*水分调整费用*/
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
) h2o ON h2o.contractresource_id = contractresource.id /*铝调整费用*/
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
) fe ON fe.contractresource_id = contractresource.id /*sell to buy*/
LEFT JOIN (
	SELECT
		cr.buy_id AS 'buy_id',
		contractall.company_code AS 'sell_counterparty',
		bls.issue_weight AS 'sell_bl_weight',
		pro.amount AS 'sell_pro_amount',
		adj.amount AS 'sell_adj_amount',
		final.amount AS 'sell_final_amount',
		ap.amount AS 'sell_ap_amount',
		p.amount AS 'sell_p_amount',
		s.amount AS 'sell_s_amount',
		sio2.amount AS 'sell_sio2_amount',
		h2o.amount AS 'sell_h2o_amount',
		al.amount AS 'sell_al_amount',
		lump.amount AS 'sell_lump_amount',
		ni.amount AS 'sell_ni_amount',
		size.amount AS 'sell_size_amount',
		fe.amount AS 'sell_fe_amount',
		(
			IFNULL(pro.amount, 0) + IFNULL(adj.amount, 0) + IFNULL(final.amount, 0) + IFNULL(ap.amount, 0) + IFNULL(p.amount, 0) + IFNULL(s.amount, 0) + IFNULL(sio2.amount, 0) + IFNULL(h2o.amount, 0) + IFNULL(al.amount, 0) + IFNULL(lump.amount, 0) + IFNULL(ni.amount, 0) + IFNULL(size.amount, 0) + IFNULL(fe.amount, 0)
		) AS 'sell_sum'
	FROM
		(
			SELECT
				cr.id AS 'id',
				contractresource.id AS 'buy_id',
				contractresource.resource_ref AS 'resource_ref',
				cr.contract_id
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*上下家、船名*/
	LEFT JOIN (
		SELECT
			contract.id,
			contract.role_id,
			company.company_code,
			shipcse.ship_name
		FROM
			contract
		LEFT JOIN company ON company.id = contract.counterparty_id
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
	) contractall ON contractall.id = cr.contract_id /*提单*/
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
	) bls ON bls.resource_id = cr.id /*首款费用*/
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
	) pro ON pro.contractresource_id = cr.id /*二次费用*/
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
	) adj ON adj.contractresource_id = cr.id /*尾款费用*/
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
	) final ON final.contractresource_id = cr.id /*定金费用*/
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
	) ap ON ap.contractresource_id = cr.id /*磷调整费用*/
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
	) p ON p.contractresource_id = cr.id /*硫调整费用*/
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
	) s ON s.contractresource_id = cr.id /*硅调整费用*/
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
	) sio2 ON sio2.contractresource_id = cr.id /*水分调整费用*/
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
	) h2o ON h2o.contractresource_id = cr.id /*铝调整费用*/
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
	) al ON al.contractresource_id = cr.id /*块矿溢价费用*/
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
	) lump ON lump.contractresource_id = cr.id /*镍调整费用*/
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
	) ni ON ni.contractresource_id = cr.id /*Size调整费用*/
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
	) size ON size.contractresource_id = cr.id /*铁调整费用*/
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
	) fe ON fe.contractresource_id = cr.id
	WHERE
		adj.amount IS NOT NULL
) selltobuy ON selltobuy.buy_id = contractresource.id
WHERE
	adj.amount IS NOT NULL /*除去已对应的sell*/
AND contractresource.id NOT IN (
	SELECT
		cr.id
	FROM
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
)