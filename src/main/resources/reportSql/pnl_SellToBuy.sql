SELECT
		cr.buy_id AS 'buy_id',
		cr.id AS 'sell_id',
		contractall.company_code AS 'Sell_To',
		cr.price_short_form AS 'Sell_Price',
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
		) AS 'ExportAmount',
		mtd.mtd AS 'Sell_Price_Fixed'
	FROM
		(
			SELECT
				cr.id AS 'id',
				contractresource.id AS 'buy_id',
				contractresource.price_short_form,
				contractresource.resource_ref AS 'resource_ref',
				cr.contract_id
			FROM
				contractresource
			INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
		) cr /*下家*/
	LEFT JOIN (
		SELECT
			contract.id,
			company.company_code
		FROM
			contract
		LEFT JOIN company ON company.id = contract.regard_counterparty_id
	) contractall ON contractall.id = cr.contract_id 
/*首款费用*/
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
	) pro ON pro.contractresource_id = cr.id 
/*二次费用*/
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
/*尾款费用*/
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
	) final ON final.contractresource_id = cr.id 
/*定金费用*/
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
	) ap ON ap.contractresource_id = cr.id 
/*磷调整费用*/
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
	) p ON p.contractresource_id = cr.id 
/*硫调整费用*/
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
	) s ON s.contractresource_id = cr.id 
/*硅调整费用*/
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
	) sio2 ON sio2.contractresource_id = cr.id 
/*水分调整费用*/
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
	) h2o ON h2o.contractresource_id = cr.id 
/*铝调整费用*/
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
	) al ON al.contractresource_id = cr.id 
/*块矿溢价费用*/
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
	) lump ON lump.contractresource_id = cr.id 
/*镍调整费用*/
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
	) ni ON ni.contractresource_id = cr.id 
/*Size调整费用*/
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
	) size ON size.contractresource_id = cr.id 
/*铁调整费用*/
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
	/*MTD*/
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
	)mtd ON mtd.contract_resource_id=cr.id
	WHERE
		adj.amount IS NOT NULL OR final.amount IS NOT NULL