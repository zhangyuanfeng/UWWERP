SELECT
	CASE contract.role_id
WHEN 1 THEN
	selluser.userid
ELSE
	contractperson.username
END AS SELLER,
 csource.resource_ref AS PCTRREF,
 shipcse.`name` AS VESSEL_NAME,
 csource.quantity AS IMPORT_QTY,
 COALESCE (csource.quantity, 0) - COALESCE (csource.balance_qty, 0) AS QTY_AVAILABLE,
 CASE contract.role_id
WHEN 1 THEN
	(
		CASE
		WHEN lcment.lc_date IS NOT NULL THEN
			'Y'
		ELSE
			'N'
		END
	)
END AS LCIMPORT_ISSUE_DATE,
 FE_DISCHARGE.`value` AS FE,
 SI_DISCHARGE.`value` AS SI,
 AL_DISCHARGE.`value` AS AL,
 P_DISCHARGE.`value` AS P,
 S_DISCHARGE.`value` AS S,
 H2O_DISCHARGE.`value` AS H2O,
 contract.contract_id AS SCTRREF,
 disport.`name` AS DISPORT,
 loadport.`name` AS LOADPORT,
 grades.cn_name AS GRADE,
 CASE contract.role_id
WHEN 1 THEN
	contractperson.username
ELSE
	selluser.userid
END AS BUYER,
 csource.balance_qty AS EXPORT_QTY,
 CASE contract.role_id
WHEN 2 THEN
	(
		CASE
		WHEN lcment.lc_date IS NOT NULL THEN
			'Y'
		ELSE
			'N'
		END
	)
END AS LCEXPORT_ISSUE_DATE,
 contract.io_number AS IONUMBER
FROM
	contract
INNER JOIN `user` selluser ON selluser.id = contract.counterparty_id
INNER JOIN contractresource csource ON contract.id = csource.contract_id
LEFT JOIN (
	SELECT DISTINCT
		cse.contract_id,
		ship.`name`
	FROM
		ship
	INNER JOIN contract_shipment_event cse ON ship.id = cse.vessel_id
) AS shipcse ON shipcse.contract_id = contract.id
INNER JOIN (
	SELECT
		contractresource.contract_id,
		lcdate.lc_date
	FROM
		contractresource
	INNER JOIN (
		SELECT
			lc_resource_mapping.resource_id,
			letterofcredit.lc_date
		FROM
			letterofcredit
		INNER JOIN lc_resource_mapping ON lc_resource_mapping.lc_id = letterofcredit.id
	) lcdate ON contractresource.id = lcdate.resource_id
) AS lcment ON lcment.contract_id = contract.id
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
				) t2
			WHERE
				t2.contractresource_id = t1.contractresource_id
			AND t2.event_id > t1.event_id
		)
) AS H2O_DISCHARGE ON H2O_DISCHARGE.contract_id = contract.id
LEFT JOIN `port` loadport ON loadport.id = contract.load_location_id
LEFT JOIN `port` disport ON disport.id = contract.unload_location_id
LEFT JOIN (
	SELECT
		commodity.cn_name,
		contract_id
	FROM
		contractresource
	INNER JOIN commodity ON commodity_id = commodity.id
) AS grades ON grades.contract_id = contract.id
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
				`user`.userid AS username
			FROM
				contract
			INNER JOIN contractresource ON contractresource.contract_id = contract.id
			LEFT JOIN `user` ON `user`.id = contract.counterparty_id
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
						`user`.userid AS username
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
					LEFT JOIN `user` ON `user`.id = contract.counterparty_id
				) t2
			WHERE
				t1.counterparty_resource = t2.ci
		)
) AS contractperson ON contractperson.id = contract.id