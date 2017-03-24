SELECT
	CASE contract.role_id
WHEN 2 THEN
	selluser.company_name
ELSE
	contractperson.username
END AS BUYER,
 csource.resource_ref AS SCTRREF,
 grades.cn_name AS GRADE,
 csource.quantity AS IMPORT_QTY,
 shipcse.`name` AS VESSEL_NAME,
 DMT_DISCHARGE.`value` AS DMT,
 contract.load_date_start AS LOAD_DATE,
 contractperson.buyPSF AS BUY_PRICE_SHORT_FORM,
 CASE contract.role_id
WHEN 1 THEN
	selluser.company_name
ELSE
	contractperson.username
END AS SELLER,
 csource.balance_qty AS EXPORT_QTY,
 contract.unload_date_end AS UNLOAD_DATE,
 CASE contract.role_id
WHEN 2 THEN
	csource.price_short_form
END AS SELL_PRICE_SHORT_FORM,
 disport.`name` AS DISPORT,
 FE_DISCHARGE.`value` AS FE,
 SI_DISCHARGE.`value` AS SI,
 AL_DISCHARGE.`value` AS AL,
 P_DISCHARGE.`value` AS P,
 S_DISCHARGE.`value` AS S,
 H2O_DISCHARGE.`value` AS H2O
FROM
	contract
LEFT JOIN company selluser ON selluser.id = contract.counterparty_id
LEFT JOIN `port` disport ON disport.id = contract.unload_location_id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 2
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 2
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS FE_DISCHARGE ON FE_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 12
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 12
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS SI_DISCHARGE ON SI_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 11
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 11
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS AL_DISCHARGE ON AL_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 10
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 10
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS P_DISCHARGE ON P_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 3
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 3
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS S_DISCHARGE ON S_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 9
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 9
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS H2O_DISCHARGE ON H2O_DISCHARGE.contract_id = contract.id
LEFT JOIN (
	SELECT
		commodity.cn_name,
		contract_id
	FROM
		contractresource
	INNER JOIN commodity ON commodity_id = commodity.id
	GROUP BY
		contract_id
) AS grades ON grades.contract_id = contract.id
LEFT JOIN contractresource csource ON contract.id = csource.contract_id
LEFT JOIN (
	SELECT DISTINCT
		cse.contract_id,
		ship.`name`
	FROM
		ship
	INNER JOIN contract_shipment_event cse ON ship.id = cse.vessel_id
	GROUP BY
		cse.contract_id
) AS shipcse ON contract.id = shipcse.contract_id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				contract.id,
				contractresource.id AS ci,
				contractresource.counterparty_resource,
				contract.counterparty_id,
				company.company_name AS username,
				contractresource.price_short_form AS buyPSF
			FROM
				contract
			INNER JOIN contractresource ON contractresource.contract_id = contract.id
			LEFT JOIN company ON company.id = contract.counterparty_id
		) t1
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						contract.id,
						contractresource.id AS ci,
						contractresource.counterparty_resource,
						contract.counterparty_id,
						company.company_name AS username,
						contractresource.price_short_form AS buyPSF
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
					LEFT JOIN company ON company.id = contract.counterparty_id
				) t2
			WHERE
				t1.counterparty_resource = t2.ci
		)
) AS contractperson ON contractperson.id = contract.id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				rc.contractresource_id,
				contractresource.contract_id,
				rc.event_id,
				pi.index_code,
				rc.`value`
			FROM
				resource_component rc
			LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
			INNER JOIN (
				SELECT
					price_index.id,
					price_index.index_code
				FROM
					price_index
			) pi ON rc.component_id = pi.id
			WHERE
				rc.component_id = 8
			AND rc.event_id IS NOT NULL
			GROUP BY
				contractresource.contract_id
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						rc.contractresource_id,
						contractresource.contract_id,
						rc.event_id,
						pi.index_code,
						rc.`value`
					FROM
						resource_component rc
					LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
					INNER JOIN (
						SELECT
							price_index.id,
							price_index.index_code
						FROM
							price_index
					) pi ON rc.component_id = pi.id
					WHERE
						rc.component_id = 8
					AND rc.event_id IS NOT NULL
					GROUP BY
						contractresource.contract_id
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS DMT_DISCHARGE ON DMT_DISCHARGE.contract_id = contract.id