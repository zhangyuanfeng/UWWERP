SELECT
	STR_TO_DATE(lc.last_day,"%Y-%m-%d") AS 'due_date',
	lcq.latest_issue_date AS 'request_latest_issue_date',
	lcq.request_date AS 'request_date',
	contractresource.resource_ref,
	contract.contract_id AS 'contract_ref',
	lcq.comment AS 'comment',
	lcq.pic_comment AS 'picComment',
	beneficiarycompany.company_name AS 'bene',
	loc.lc_amount AS 'amount',
	TRIM(
		CONCAT(
			CASE
			WHEN loc.positive_tolerance IS NOT NULL THEN
				CONCAT('+', loc.positive_tolerance)
			ELSE
				''
			END,
			'/',
			CASE
		WHEN loc.negative_tolerance IS NOT NULL THEN
			CONCAT('-', loc.negative_tolerance)
		ELSE
			''
		END
		)
	) AS 'tolerance',
	IFNULL(CONCAT(
		shipevent.eventName,
		shipevent.eventTime
	),CONCAT('Laycan ',DATE_FORMAT(contractresource.laycan_start_date,'%y%m%d'),'-',DATE_FORMAT(contractresource.laycan_end_date,'%y%m%d'))) AS 'vessel_mov',
	shipcse.ship_name AS 'vessel_name',
	contractresource.quantity,
	`user`.userid,
	IFNULL(CASE
WHEN contract.role_id = 1 THEN
	bc.counterparty_name
WHEN contract.role_id = 2 THEN
	sc.company_name
END,'未销售') AS 'buyer',
 issuingBankcompany.company_code AS 'issuingBank',
 item.`name` AS 'status'
FROM
lc_request lcq
LEFT JOIN contractresource ON lcq.resource_id = contractresource.id
LEFT JOIN contract ON contractresource.contract_id = contract.id
LEFT JOIN company sc ON sc.id = contract.counterparty_id
LEFT JOIN `user` ON `user`.id = contract.operation_user_id
LEFT JOIN (
	SELECT
		*
	FROM
		lc_resource_mapping
	GROUP BY
		resource_id
) lrm ON lrm.resource_id = contractresource.id
LEFT JOIN letterofcredit loc ON loc.id = lrm.lc_id
LEFT JOIN item ON item.id = loc.status_id
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN company issuingBankcompany ON issuingBankcompany.id = loc.issue_bank_id
LEFT JOIN company beneficiarycompany ON beneficiarycompany.id = contract.ship_counterparty_id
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
) shipcse ON contract.id = shipcse.contract_id
LEFT JOIN (
	SELECT
		contractresource_id,
		item.`name` AS eventName,
		date_format(max(event_time), '%y%m%d') AS eventTime
	FROM
		contract_shipment_event
	LEFT JOIN item ON item.id = subevent_type
	WHERE
		event_id = 224
	GROUP BY
		contractresource_id
) shipevent ON contractresource.id = shipevent.contractresource_id
LEFT JOIN (
	SELECT
		cr.id,
		contractall.counterparty_name
	FROM
		contractresource
	LEFT JOIN contractresource cr ON contractresource.counterparty_resource = cr.id
	LEFT JOIN (
		SELECT
			contract.id,
			company.company_name AS 'counterparty_name'
		FROM
			contract
		LEFT JOIN company ON company.id = contract.counterparty_id
	) contractall ON contractresource.contract_id = contractall.id
	WHERE
		contractresource.id IN (
			SELECT
				counterparty_map.ci
			FROM
				(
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
				) AS counterparty_map
		)
) bc ON bc.id = contractresource.id
LEFT JOIN (
	SELECT
		id,
		last_day
	FROM
		(
			SELECT
				id,
				CASE
			WHEN date_type = 'CD' THEN
				DATE_ADD(
					cd_event_date,
					INTERVAL date_value DAY
				)
			WHEN date_type = 'LD' THEN
				DATE_ADD(
					ld_event_date,
					INTERVAL date_value DAY
				)
			WHEN date_type = 'DD' THEN
				date_value
			WHEN date_type = 'SD' THEN
				DATE_ADD(
					sd_event_date,
					INTERVAL date_value DAY
				)
			WHEN date_type = 'DC' THEN
				DATE_ADD(
					dc_event_date,
					INTERVAL date_value DAY
				)
			ELSE
				NULL
			END last_day
			FROM
				(
					SELECT
						c.id,
						SUBSTR(
							c.payment_due_date
							FROM
								1 FOR 2
						) AS date_type,
						SUBSTR(
							c.payment_due_date
							FROM
								3 FOR LENGTH(c.payment_due_date)
						) AS date_value,
						DATE(lg.lc_date) AS lc_date,
						DATE(c.contract_date) AS cd_event_date,
						DATE(ld.event_time) AS ld_event_date,
						DATE(sd.event_time) AS sd_event_date,
						DATE(dc.event_time) AS dc_event_date
					FROM
						contract c
					LEFT JOIN (
						SELECT
							lr.contract_id,
							lr.lc_date
						FROM
							(
								SELECT
									r.contract_id,
									l.lc_date
								FROM
									contractresource r
								LEFT JOIN lc_resource_mapping lm ON lm.resource_id = r.id
								LEFT JOIN letterofcredit l ON l.id = lm.lc_id
								WHERE
									l.status_id = 121
								ORDER BY
									l.request_date
							) lr
						GROUP BY
							lr.contract_id
					) lg ON lg.contract_id = c.id
					LEFT JOIN (
						SELECT
							e.contract_id,
							e.event_time
						FROM
							(
								SELECT
									e.contract_id,
									e.event_time
								FROM
									contract_shipment_event e
								WHERE
									e.event_id = 18
								ORDER BY
									e.event_time
							) e
						GROUP BY
							e.contract_id
					) ld ON ld.contract_id = c.id
					LEFT JOIN (
						SELECT
							e.contract_id,
							e.event_time
						FROM
							(
								SELECT
									e.contract_id,
									e.event_time
								FROM
									contract_shipment_event e
								WHERE
									e.event_id = 313
								ORDER BY
									e.event_time
							) e
						GROUP BY
							e.contract_id
					) sd ON sd.contract_id = c.id
					LEFT JOIN (
						SELECT
							e.contract_id,
							e.event_time
						FROM
							(
								SELECT
									e.contract_id,
									e.event_time
								FROM
									contract_shipment_event e
								WHERE
									e.event_id = 356
								ORDER BY
									e.event_time
							) e
						GROUP BY
							e.contract_id
					) dc ON dc.contract_id = c.id
					WHERE
						IFNULL(c.payment_term_id, - 1) = 12
					AND LENGTH(
						IFNULL(c.payment_due_date, '')
					) > 2
				) lx
		) lm
	WHERE
		last_day IS NOT NULL
) lc ON lc.id = contractresource.contract_id
WHERE
	contract.payment_term_id IS NOT NULL AND contractresource.is_request_lc = true AND lcq.edit_status IN (0,1)