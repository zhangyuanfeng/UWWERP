SELECT
	CASE
WHEN csource.resource_ref IS NULL THEN
	contract.contract_id
ELSE
	csource.resource_ref
END AS BUY_REF,
 shipcse.ship_name AS VESSEL_NAME,
 CASE
WHEN load_fe.contract_id IS NOT NULL THEN
	'PortValue'
ELSE
	'TypicalValue'
END AS QUALITY,
 CASE
WHEN load_fe.contract_id IS NOT NULL THEN
	load_fe.`value`
ELSE
	FE_DISCHARGE.`value`
END AS FE,
 CASE
WHEN load_si.contract_id IS NOT NULL THEN
	load_si.`value`
ELSE
	SI_DISCHARGE.`value`
END AS SI,
 CASE
WHEN load_al.contract_id IS NOT NULL THEN
	load_al.`value`
ELSE
	AL_DISCHARGE.`value`
END AS AL,
 CASE
WHEN load_p.contract_id IS NOT NULL THEN
	load_p.`value`
ELSE
	P_DISCHARGE.`value`
END AS P,
 CASE
WHEN load_s.contract_id IS NOT NULL THEN
	load_s.`value`
ELSE
	S_DISCHARGE.`value`
END AS S,
 CASE
WHEN load_h2o.contract_id IS NOT NULL THEN
	load_h2o.`value`
ELSE
	H2O_DISCHARGE.`value`
END AS H2O,
 csource.quantity AS IMPORT_QTY,
 csource.balance_qty AS BALANCE_QTY,
 csource.disport_name AS DISPORT,
 grades.cn_name AS GRADE,
 ship_dynamic.ship_dynamic AS 'SHIP_DYNAMIC',
 CASE contract.role_id
WHEN 1 THEN
	'Y'
ELSE
	'N'
END AS BUY_CONTRACT,
 CASE
WHEN buy_lc.lc_date IS NULL THEN
	'N'
ELSE
	'Y'
END AS BUY_LC,
 CASE
WHEN contractperson.contractperson_counterparty_resource = csource.id THEN
	contractperson.contractperson_resource_ref
END AS SELL_REF,
 CASE
WHEN contractperson.contractperson_counterparty_resource = csource.id THEN
	contractperson.contractperson_role_id
END AS SELL_CONTRACT,
 CASE
WHEN sell_lc.lc_date IS NULL THEN
	'N'
ELSE
	'Y'
END AS SELL_LC,
 csource.price_short_form AS BUY_PRICE_SHORT_FORM,
 CASE
WHEN contractperson.contractperson_counterparty_resource = csource.id THEN
	contractperson.contractperson_price_short_from
END AS SELL_PRICE_SHORT_FORM
FROM
	contract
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
		TRIM(
			GROUP_CONCAT(
				commodity.cn_name SEPARATOR '/'
			)
		) AS 'cn_name',
		contract_id
	FROM
		contractresource
	INNER JOIN commodity ON commodity_id = commodity.id
	GROUP BY
		contract_id
) AS grades ON grades.contract_id = contract.id
INNER JOIN (
	SELECT
		contractresource.*, TRIM(
			GROUP_CONCAT(`port`.`name` SEPARATOR '/')
		) AS 'disport_name'
	FROM
		contractresource
	INNER JOIN `port` ON `port`.id = contractresource.discharging_port_id
	GROUP BY
		contractresource.contract_id
) csource ON csource.contract_id = contract.id /*����*/
LEFT JOIN (
	SELECT
		contract_shipment_event.contract_id,
		TRIM(
			GROUP_CONCAT(ship.`name` SEPARATOR '/')
		) AS 'ship_name'
	FROM
		contract_shipment_event
	INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
	WHERE
		contract_shipment_event.event_id = 170
	GROUP BY
		contract_shipment_event.contract_id
) AS shipcse ON contract.id = shipcse.contract_id
LEFT JOIN (
	SELECT
		cidTocpid.contract_id,
		TRIM(
			GROUP_CONCAT(
				cidTocpid.contractperson_counterparty_resource SEPARATOR '/'
			)
		) AS 'contractperson_counterparty_resource',
		TRIM(
			GROUP_CONCAT(
				cidTocpid.contractperson_resource_ref SEPARATOR '/'
			)
		) AS 'contractperson_resource_ref',
		TRIM(
			GROUP_CONCAT(
				cidTocpid.contractperson_role_id SEPARATOR '/'
			)
		) AS 'contractperson_role_id',
		TRIM(
			GROUP_CONCAT(
				cidTocpid.contractperson_price_short_from SEPARATOR '/'
			)
		) AS 'contractperson_price_short_from'
	FROM
		(
			SELECT
				*
			FROM
				(
					SELECT
						contract.id AS contractperson_contractid,
						CASE contract.role_id
					WHEN 2 THEN
						'Y'
					ELSE
						'N'
					END AS contractperson_role_id,
					contractresource.id AS ci,
					contractresource.counterparty_resource AS contractperson_counterparty_resource,
					contractresource.resource_ref AS contractperson_resource_ref,
					contractresource.price_short_form AS contractperson_price_short_from,
					contract.counterparty_id,
					`user`.userid AS username,
					contractresource.price_short_form AS buyPSF
				FROM
					contract
				INNER JOIN contractresource ON contractresource.contract_id = contract.id
				LEFT JOIN `user` ON `user`.id = contract.counterparty_id
				WHERE
					contract.role_id = 2
				AND contractresource.counterparty_resource IS NOT NULL
				) t1
			LEFT JOIN contractresource ON t1.contractperson_counterparty_resource = contractresource.id
			WHERE
				NOT EXISTS (
					SELECT
						*
					FROM
						(
							SELECT
								contract.id AS contractperson_contractid,
								CASE contract.role_id
							WHEN 2 THEN
								'Y'
							ELSE
								'N'
							END AS contractperson_role_id,
							contractresource.id AS ci,
							contractresource.counterparty_resource AS contractperson_counterparty_resource,
							contractresource.resource_ref AS contractperson_resource_ref,
							contractresource.price_short_form AS contractperson_price_short_from,
							contract.counterparty_id,
							`user`.userid AS username,
							contractresource.price_short_form AS buyPSF
						FROM
							contract
						INNER JOIN contractresource ON contractresource.contract_id = contract.id
						LEFT JOIN `user` ON `user`.id = contract.counterparty_id
						WHERE
							contract.role_id = 2
						AND contractresource.counterparty_resource IS NOT NULL
						) t2
					WHERE
						t2.contractperson_counterparty_resource = t1.ci
				)
		) cidTocpid
	GROUP BY
		cidTocpid.contract_id
) AS contractperson ON contractperson.contract_id = contract.id
LEFT JOIN (
	SELECT
		cr.contract_id,
		GROUP_CONCAT(lcdate.lc_date SEPARATOR '/') AS 'lc_date'
	FROM
		contractresource cr
	INNER JOIN (
		SELECT
			lc.lc_date,
			lrm.resource_id
		FROM
			letterofcredit lc
		INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
		GROUP BY
			lrm.resource_id
	) lcdate ON lcdate.resource_id = cr.id
	GROUP BY
		cr.contract_id
) AS buy_lc ON buy_lc.contract_id = contract.id
LEFT JOIN (
	SELECT
		s_lc.contract_id,
		GROUP_CONCAT(s_lc.lc_date SEPARATOR '/') AS 'lc_date'
	FROM
		(
			SELECT
				*
			FROM
				(
					SELECT
						cr.contract_id,
						cr.id AS contractresource_id,
						lcdate.lc_date
					FROM
						contractresource cr
					LEFT JOIN (
						SELECT
							lc.lc_date,
							lrm.resource_id
						FROM
							letterofcredit lc
						LEFT JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
						GROUP BY
							lrm.resource_id
					) lcdate ON lcdate.resource_id = cr.id
					GROUP BY
						cr.id
				) t1
			WHERE
				EXISTS (
					SELECT
						*
					FROM
						(
							(
								SELECT
									cr.contract_id,
									cr.id AS contractresource_id,
									cr.counterparty_resource,
									lcdate.lc_date
								FROM
									contractresource cr
								LEFT JOIN (
									SELECT
										lc.lc_date,
										lrm.resource_id
									FROM
										letterofcredit lc
									LEFT JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
									GROUP BY
										lrm.resource_id
								) lcdate ON lcdate.resource_id = cr.id
								GROUP BY
									cr.id
							)
						) t2
					WHERE
						t1.contractresource_id = t2.counterparty_resource
				)
		) s_lc
	GROUP BY
		s_lc.contract_id
) AS sell_lc ON sell_lc.contract_id = contract.id /*
Load value
*/
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_fe ON load_fe.contract_id = contract.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_si ON load_si.contract_id = contract.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_al ON load_al.contract_id = contract.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_p ON load_p.contract_id = contract.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_s ON load_s.contract_id = contract.id
LEFT JOIN (
	SELECT
		rc.contractresource_id,
		contractresource.contract_id,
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
	AND rc.event_id IS NULL
	AND rc.bl_id IS NOT NULL
	AND rc.dd_id IS NULL
	AND rc.component_value_stage LIKE '%Load%'
	GROUP BY
		contractresource.contract_id
) load_h2o ON load_h2o.contract_id = contract.id /*������̬*/
LEFT JOIN (
	SELECT
		contract_shipment_event.contract_id,
		TRIM(
			GROUP_CONCAT(
				CONCAT(
					contract_shipment_event.event_time,
					'  ',
					contract_shipment_event.detail
				) SEPARATOR '/'
			)
		) AS 'ship_dynamic'
	FROM
		contract_shipment_event
	WHERE
		contract_shipment_event.event_id = 224
	GROUP BY
		contract_shipment_event.contract_id
) ship_dynamic ON ship_dynamic.contract_id = contract.id
WHERE
	contract.role_id = 1 /*ֻ��ʾActive_Resource_Flag ���� 0 �� ��ͬ*/
AND contract.status_id IN (
	SELECT
		contract_status.id
	FROM
		contract_status
	WHERE
		contract_status.active_resource_flag > 0
)
ORDER BY BUY_REF DESC