SELECT
	c.id AS contractId,
	c.contract_id AS contractRef,
	t.cost_center AS costCenterCode,
	IFNULL(lc.lc_status, 'Normal') AS lcStatus,
	str_to_date(lc.last_day, '%Y-%m-%d') AS lcDueDate,
	IFNULL(ciq.ciq_status, 'Normal') AS ciqStatus,
	str_to_date(ciq.last_day, '%Y-%m-%d') AS ciqDueDate,
	IFNULL(iv.iv_status, 'Normal') AS ivStatus,
	str_to_date(iv.iv_due_date,'%Y-%m-%d') AS ivDueDate,
	v.vessel_name as vessel
FROM
	contract c
LEFT JOIN company_team t ON t.id = c.cost_center
LEFT JOIN (
	-- �����ڽ��бȽϣ�����lc_date��Ϊ�Ƿ����lc������
	SELECT
		id,
		last_day,
		CASE
	WHEN today < seven_day THEN
		'Normal'
	WHEN today <= last_day THEN
		CASE
	WHEN lc_date IS NULL THEN
		'Soon Due'
	ELSE
		'Normal'
	END
	ELSE
		CASE
	WHEN lc_date IS NULL THEN
		'Past Due'
	ELSE
		CASE
	WHEN lc_date <= last_day THEN
		'Normal'
	ELSE
		'Completed With Past Due'
	END
	END
	END lc_status
	FROM
		(
			-- �����ڽ���Ԥ����
			SELECT
				id,
				CURDATE() AS today,
				CASE
			WHEN date_type = 'CD' THEN
				DATE_ADD(
					cd_date,
					INTERVAL date_value DAY
				)
			WHEN date_type = 'LD' THEN
				DATE_ADD(
					ld_date,
					INTERVAL date_value DAY
				)
			WHEN date_type = 'DD' THEN
				date_value
			WHEN date_type = 'SD' THEN
				DATE_ADD(
					sd_date,
					INTERVAL date_value DAY
				)			
			ELSE
				NULL
			END last_day,
			CASE
		WHEN date_type = 'CD' THEN
			DATE_SUB(
				DATE_ADD(
					cd_date,
					INTERVAL date_value DAY
				),
				INTERVAL 7 DAY
			)
		WHEN date_type = 'LD' THEN
			DATE_SUB(
				DATE_ADD(
					ld_date,
					INTERVAL date_value DAY
				),
				INTERVAL 7 DAY
			)
		WHEN date_type = 'DD' THEN
			DATE_SUB(date_value, INTERVAL 7 DAY)
		WHEN date_type = 'SD' THEN
			DATE_SUB(
				DATE_ADD(
					sd_date,
					INTERVAL date_value DAY
				),
				INTERVAL 7 DAY
			)
		
		ELSE
			NULL
		END seven_day,
		lc_date
	 FROM
		(
			-- �ҳ���ͬ�ڲ�ͬγ������ص�����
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
				DATE(c.contract_date) AS cd_date,
				DATE(ld.ld_date) AS ld_date,
				DATE(sd.sd_date) AS sd_date
				
			FROM
				contract c
			LEFT JOIN (				
				-- LC Date
				SELECT
					r.contract_id,
					date(MIN(l.lc_date)) AS lc_date
				FROM
					contractresource r
				LEFT JOIN lc_resource_mapping lm ON lm.resource_id = r.id
				LEFT JOIN letterofcredit l ON l.id = lm.lc_id
				WHERE
					l.status_id = 121
				GROUP BY
					r.contract_id
			) lg ON lg.contract_id = c.id
			LEFT JOIN (				
				-- Loading Quantity
				SELECT
					e.contract_id,
					date(MIN(e.event_time)) as ld_date
				FROM
					contract_shipment_event e
				WHERE
					e.event_id = 18
				GROUP BY
					e.contract_id			
			) ld ON ld.contract_id = c.id
			LEFT JOIN (				
				-- Singapore ETA
				SELECT
					e.contract_id,
					date(MIN(e.event_time)) as sd_date
				FROM
					contract_shipment_event e
				WHERE
					e.event_id = 313
				GROUP BY
					e.contract_id			
			) sd ON sd.contract_id = c.id			
			WHERE
				 LENGTH(IFNULL(c.payment_due_date, '')) > 2
		) lx
	) lm
	WHERE
		last_day IS NOT NULL
) lc ON lc.id = c.id
LEFT JOIN (
	SELECT
		contract_id,
		GROUP_CONCAT(last_day SEPARATOR ' / ') last_day,
		GROUP_CONCAT(ciq_status SEPARATOR ' / ') ciq_status
	FROM
	(
		SELECT
			id AS contract_id,
			last_day,
			CASE
		WHEN today < seven_day THEN
			'Normal'
		WHEN today <= last_day THEN
			CASE
		WHEN dr_date IS NULL THEN
			'Soon Due'
		ELSE
			'Normal'
		END
		ELSE
			CASE
		WHEN dr_date IS NULL THEN
			'Past Due'
		ELSE
			CASE
		WHEN dr_date <= last_day THEN
			'Normal'
		ELSE
			'Completed With Past Due'
		END
		END
		END ciq_status
		FROM
			(
				SELECT
					c.id,
					CURDATE() AS today,
					DATE_ADD(
						dpn.dpn_date,
						INTERVAL c.ciq_due_date DAY
					) AS last_day,
					DATE_SUB(
						DATE_ADD(
							dpn.dpn_date,
							INTERVAL c.ciq_due_date DAY
						),
						INTERVAL 7 DAY
					) AS seven_day,
					dr.dr_date
				FROM
					contract c
				LEFT JOIN contractresource r ON r.contract_id = c.id
				LEFT JOIN (				
					SELECT
						c.id AS contract_id,
						r.id AS resource_id,
						date(MIN(e.event_time)) AS dpn_date
					FROM
						contract c
					LEFT JOIN contractresource r ON r.contract_id = c.id
					LEFT JOIN contract_shipment_event e ON e.subevent_type = 211
					AND CASE
					WHEN c.role_id = 1 THEN
						e.contractresource_id = r.id
					ELSE
						e.contractresource_id = r.counterparty_resource
					END
					GROUP BY
						r.id				
				) dpn ON dpn.resource_id = r.id
				LEFT JOIN (
					SELECT
						e.contractresource_id,
						date(MIN(e.event_time)) AS dr_date
					FROM
						contract_shipment_event e
					WHERE
						e.event_id = 20
					GROUP BY
						e.contractresource_id
				) dr ON dr.contractresource_id = r.id
			) c
		WHERE
			last_day IS NOT NULL
	)d
	GROUP BY d.contract_id
) ciq ON ciq.contract_id = c.id
LEFT JOIN (
		SELECT 
			c.id,
			'Invoice not completed' as iv_status,
			DATE_ADD(date(ci.update_time),INTERVAL Case WHEN r.name = 'Buy' THEN 5 else 7 end DAY) as iv_due_date
		FROM contract_invoice ci
		LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
		left JOIN contract_cost cc ON cc.id = cid.cost_id
		LEFT JOIN contract c ON c.id = cc.contract_id
		LEFT JOIN item p ON p.id = ci.payment_mode_id
		LEFT JOIN item s ON s.id = ci.invoice_status_id
		left JOIN item r ON r.id = c.role_id
		where p.name = 'TT' AND s.name = 'Approved' 
		and  CURDATE() > DATE_ADD(date(ci.update_time),INTERVAL Case WHEN r.name = 'Buy' THEN 5 else 7 end DAY)
		group by c.id
) iv ON iv.id = c.id
LEFT JOIN (		
	SELECT
		c.id AS contract_id,		
		GROUP_CONCAT(
			DISTINCT s.vesselName SEPARATOR ' / '
		) vessel_name
	FROM
		contract c
	LEFT JOIN item i ON i.id = c.role_id
	LEFT JOIN contractresource r ON r.contract_id = c.id
	LEFT JOIN (
		SELECT
			s.`name` AS vesselName,
			e.contractresource_id
		FROM
			contract_shipment_event e
		LEFT JOIN item t ON t.id = e.event_id
		LEFT JOIN ship s ON s.id = e.vessel_id
		WHERE
			t.`name` = 'Vessel Nomination'
	) s ON s.contractresource_id = CASE
	WHEN i.`name` = 'Buy' THEN
		r.id
	ELSE
		r.counterparty_resource
	END
	GROUP BY
		c.id
) v ON v.contract_id = c.id

WHERE
 lc.lc_status = 'Soon Due' OR ciq.ciq_status = 'Soon Due'
 or lc.lc_status = 'Past Due' OR ciq.ciq_status = 'Past Due'
or iv.iv_status = 'Invoice not completed'