SELECT
	c.id,
	c.contract_id as contractRef,
	cr.resourceRef,
	cr.exportContractRef,
	IFNULL(lc.lc_status, 'Normal') AS lcStatus,
	str_to_date(lc.last_day, '%Y-%m-%d') as lcDueDate,
	IFNULL(ciq.ciq_status, 'Normal') as ciqStatus,
	str_to_date(ciq.last_day, '%Y-%m-%d') as ciqDueDate
	
FROM
	contract c

LEFT JOIN (	
	-- 获取资源编号和出口合同编号
	SELECT
		i.name,
		c.id AS contractId,
		GROUP_CONCAT(DISTINCT (CASE WHEN i.`name` = 'Buy' THEN r.resource_ref ELSE cr.resource_ref END) SEPARATOR ' / ') resourceRef,
		GROUP_CONCAT(DISTINCT (CASE WHEN i.`name` = 'Buy' THEN cc.contract_id ELSE NULL END) SEPARATOR ' / ') AS exportContractRef
	FROM contract c
	LEFT JOIN item i ON i.id = c.role_id
	LEFT JOIN  contractresource r on r.contract_id = c.id
	LEFT JOIN contractresource cr on CASE WHEN i.`name` = 'Buy' THEN cr.counterparty_resource = r.id ELSE cr.id = r.counterparty_resource END
	LEFT JOIN contract cc on cc.id = cr.contract_id	
	GROUP BY c.id

) cr ON cr.contractId = c.id
LEFT JOIN (
	-- 对日期进行比较，并以lc_date作为是否存在lc的依据
	SELECT
		id,
		last_day,
		CASE 
			WHEN today < seven_day THEN 'Normal'
			WHEN today <= last_day THEN 
					CASE WHEN lc_date IS NULL THEN 'Soon Due'
					ELSE 'Normal' END			
			ELSE 
					CASE WHEN lc_date IS NULL THEN 'Past Due'
					ELSE 
							CASE WHEN  lc_date <= last_day THEN 'Normal'
							ELSE 'Completed With Past Due'  END
					END
			END lc_status
	FROM(
		-- 对日期进行预处理
		SELECT
			id,
			CURDATE() as today,
			CASE 
					WHEN date_type = 'CD' THEN DATE_ADD(cd_event_date,INTERVAL date_value DAY)
					WHEN date_type = 'LD' THEN DATE_ADD(ld_event_date,INTERVAL date_value DAY)
					WHEN date_type = 'DD' THEN date_value
					WHEN date_type = 'SD' THEN DATE_ADD(sd_event_date,INTERVAL date_value DAY)
					WHEN date_type = 'DC' THEN DATE_ADD(dc_event_date,INTERVAL date_value DAY)
			ELSE NULL END last_day,
			CASE 
					WHEN date_type = 'CD' THEN DATE_SUB(DATE_ADD(cd_event_date,INTERVAL date_value DAY), INTERVAL 7 DAY) 
					WHEN date_type = 'LD' THEN DATE_SUB(DATE_ADD(ld_event_date,INTERVAL date_value DAY), INTERVAL 7 DAY) 
					WHEN date_type = 'DD' THEN DATE_SUB(date_value, INTERVAL 7 DAY) 
					WHEN date_type = 'SD' THEN DATE_SUB(DATE_ADD(sd_event_date,INTERVAL date_value DAY), INTERVAL 7 DAY) 
					WHEN date_type = 'DC' THEN DATE_SUB(DATE_ADD(dc_event_date,INTERVAL date_value DAY), INTERVAL 7 DAY) 
			ELSE NULL END seven_day,
			lc_date
		FROM (
			-- 找出合同在不同纬度上相关的日期
			SELECT
				c.id,
				SUBSTR(c.payment_due_date FROM 1 FOR 2) AS date_type,
				SUBSTR(c.payment_due_date FROM 3 FOR LENGTH(c.payment_due_date)) AS date_value,
				DATE(lg.lc_date) AS lc_date,
				DATE(c.contract_date) AS cd_event_date,
				DATE(ld.event_time) AS ld_event_date,
				DATE(sd.event_time) AS sd_event_date,
				DATE(dc.event_time) AS dc_event_date				
			FROM contract c
			LEFT JOIN (
				SELECT lr.contract_id, lr.lc_date
				FROM (
					SELECT r.contract_id, l.lc_date
					FROM contractresource r
					LEFT JOIN lc_resource_mapping lm ON lm.resource_id = r.id
					LEFT JOIN letterofcredit l ON l.id = lm.lc_id
					WHERE l.status_id = 121
					ORDER BY l.request_date 
				)lr 
				GROUP BY lr.contract_id	
			) lg on lg.contract_id = c.id
			LEFT JOIN (
				SELECT e.contract_id, e.event_time
				FROM (
					SELECT e.contract_id, e.event_time
					FROM contract_shipment_event e 
					WHERE e.event_id = 18
					ORDER BY e.event_time 
				)e 
				GROUP BY e.contract_id
			)ld ON ld.contract_id = c.id
			LEFT JOIN (
				SELECT e.contract_id, e.event_time
				FROM (
					SELECT e.contract_id, e.event_time
					FROM contract_shipment_event e 
					WHERE e.event_id = 313
					ORDER BY e.event_time 
				)e 
				GROUP BY e.contract_id
			)sd ON sd.contract_id = c.id
			LEFT JOIN (
				SELECT e.contract_id, e.event_time
				FROM (
					SELECT e.contract_id, e.event_time
					FROM contract_shipment_event e 
					WHERE e.event_id = 356
					ORDER BY e.event_time 
				)e 
				GROUP BY e.contract_id
			)dc ON dc.contract_id = c.id	
			WHERE IFNULL(c.payment_term_id, -1) = 12 AND LENGTH(IFNULL(c.payment_due_date, '')) > 2
		)lx
	)lm WHERE last_day IS NOT NULL
) lc ON lc.id = c.id
LEFT JOIN (	
	SELECT 
		id AS contract_id,
		last_day,
		CASE 
			WHEN today < seven_day  THEN 'Normal'
			WHEN today < last_day  THEN
				CASE WHEN event_date is NULL THEN 'Soon Due' ELSE 'Normal' END
		ELSE
				CASE WHEN event_date IS NULL THEN 'Past Due' 
				ELSE				 
					CASE WHEN event_date <= last_day THEN 'Normal'
					ELSE 'Completed With Past Due'  
					END
				END		
		END ciq_status
	FROM (
		SELECT
			c.id,
			CURDATE() as today,
			DATE_ADD(dpo.event_date,INTERVAL c.ciq_due_date DAY) AS last_day,
			DATE_SUB(DATE_ADD(dpo.event_date,INTERVAL c.ciq_due_date DAY),INTERVAL 7 DAY)  AS	seven_day,
			dr.event_date
		FROM contract c
		LEFT JOIN(
			SELECT
				contract_id, event_date
			FROM (
				SELECT
					c.id AS contract_id,
					date(e.event_time) AS event_date
				FROM contract c
				LEFT JOIN contractresource r on r.contract_id = c.id
				LEFT JOIN contract_shipment_event e ON e.subevent_type = 211 
					AND CASE WHEN c.role_id = 1 THEN  e.contractresource_id = r.id ELSE e.contractresource_id = r.counterparty_resource END
				ORDER BY c.id
			)e
			GROUP BY e.contract_id
		)dpo ON dpo.contract_id = c.id
		LEFT JOIN(
			SELECT contract_id , event_date
			FROM (
				SELECT 
						e.contract_id,
						date(e.event_time) as event_date
				FROM contract_shipment_event e 
				WHERE e.event_id = 20
				ORDER BY e.event_time
			)e
			GROUP BY e.contract_id
		) dr ON dr.contract_id = c.id
	)c WHERE  last_day IS NOT NULL
) ciq ON ciq.contract_id= c.id
WHERE lc.lc_status = 'Completed With Past Due' OR ciq.ciq_status = 'Completed With Past Due'