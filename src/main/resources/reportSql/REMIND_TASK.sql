SELECT
	c.id,
	c.contract_id as contractRef,
	cr.resourceRef,
	cr.exportContractRef,
	cr.blDate,
	cr.vesselName,
	IFNULL(lc.lc_status, 'Normal') AS lcStatus,
	str_to_date(lc.last_day, '%Y-%m-%d') as lcDueDate,
	IFNULL(ciq.ciq_status, 'Normal') as ciqStatus,
	DATE_FORMAT(str_to_date(ciq.norDate, '%Y-%m-%d'),'%Y-%m-%d') as norDate,
	DATE_FORMAT(str_to_date(ciq.last_day, '%Y-%m-%d'),'%Y-%m-%d') as ciqDueDate,
	DATE_FORMAT(str_to_date(ciq.disportDate, '%Y-%m-%d'),'%Y-%m-%d') as ciqReceivedDate,
	i.status_name AS finalInvoiceStatus,
	company.company_code AS couterParty, IFNULL(port.DISPORT,sport.DISPORT) AS disport
FROM
	contract c
LEFT JOIN company ON company.id = c.counterparty_id
LEFT JOIN (	
	-- 获取资源编号(出口资源取对应的进口资源编号)、出口合同编号、合同的资源的提单日、合同的资源的船只
	SELECT
		c.id AS contractId,
		GROUP_CONCAT(DISTINCT (CASE WHEN i.`name` = 'Buy' THEN r.resource_ref ELSE cr.resource_ref END) SEPARATOR ' / ') resourceRef,
		GROUP_CONCAT(DISTINCT (CASE WHEN i.`name` = 'Buy' THEN cc.contract_id ELSE NULL END) SEPARATOR ' / ')  exportContractRef,
		GROUP_CONCAT(DISTINCT l.issue_date SEPARATOR ' / ') blDate,
		GROUP_CONCAT(DISTINCT s.vesselName SEPARATOR ' / ')  vesselName
	FROM contract c
	LEFT JOIN item i ON i.id = c.role_id
	LEFT JOIN contractresource r on r.contract_id = c.id
	LEFT JOIN contractresource cr on CASE WHEN i.`name` = 'Buy' THEN cr.counterparty_resource = r.id ELSE cr.id = r.counterparty_resource END
	LEFT JOIN contract cc on cc.id = cr.contract_id	
	LEFT JOIN bl_resource_mapping m on m.resource_id = r.id	
	LEFT JOIN ladingbill l on l.id = m.bl_id
	LEFT JOIN (
		SELECT
			s.`name` AS vesselName,
			e.contractresource_id
		FROM contract_shipment_event e
		LEFT JOIN item t on t.id = e.event_id
		LEFT JOIN ship s on s.id = e.vessel_id
		WHERE t.`name` = 'Vessel Nomination'
	) s on s.contractresource_id = CASE WHEN i.`name` = 'Buy' THEN r.id ELSE r.counterparty_resource END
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
		contract_id,
		GROUP_CONCAT(last_day SEPARATOR ' / ') last_day,
		GROUP_CONCAT(norDate SEPARATOR ' / ') norDate,
		GROUP_CONCAT(ciq_status SEPARATOR ' / ') ciq_status,
		GROUP_CONCAT(disportDate SEPARATOR ' / ') disportDate
	FROM (
		SELECT
			contract_id,
			resource_id,
			last_day,
			norDate,
			disportDate,
			CASE 
				WHEN today < seven_day  THEN 'Normal'
				WHEN today <= last_day  THEN
					CASE WHEN disportDate is NULL THEN 'Soon Due' ELSE 'Normal' END
				ELSE
					CASE WHEN disportDate IS NULL THEN 'Past Due' 
					ELSE				 
						CASE WHEN disportDate <= last_day THEN 'Normal'
						ELSE 'Completed With Past Due'  
						END
					END		
			END ciq_status
			
		FROM (
			SELECT
				c.id AS contract_id,
				r.id AS resource_id,
				CURDATE() as today,
				DATE_ADD(dpo.event_date,INTERVAL c.ciq_due_date DAY) AS last_day,
				DATE_SUB(DATE_ADD(dpo.event_date,INTERVAL c.ciq_due_date DAY),INTERVAL 7 DAY)  AS	seven_day,
				dpo.event_date AS norDate,
				dr.event_date	AS disportDate		
			FROM contract c
			LEFT JOIN contractresource r on r.contract_id = c.id
			LEFT JOIN(	
				SELECT
					f.contract_id,
					f.resource_id,
					CASE
						WHEN event_date IS NOT NULL THEN event_date
						WHEN other_date IS NOT NULL THEN 
							CASE 
								WHEN	commodity_country_name = 'BRAZIL' OR commodity_country_name = 'CHILE' OR
										commodity_country_name = 'PERU'  THEN 								
										DATE_ADD(other_date,INTERVAL 45 DAY)
								ELSE
									DATE_ADD(other_date,INTERVAL 15 DAY)
							END
						ELSE NULL
					END AS event_date
				FROM (
					SELECT
						contract_id, 
						resource_id,
						event_date,
						CASE 
							WHEN issue_date IS NOT NULL THEN issue_date
							WHEN laycan_end_date IS NOT NULL THEN laycan_end_date
							WHEN latest_shipment_date IS NOT NULL THEN latest_shipment_date
							ELSE NULL
						END other_date,
						commodity_country_name
					FROM (
						-- Nor事件
						SELECT
							c.id AS contract_id,
							r.id AS resource_id,
							date(MIN(e.event_time)) AS event_date,
							date(MIN(l.issue_date)) AS issue_date,
							date(r.laycan_end_date) AS laycan_end_date,
							date(r.latest_shipment_date) AS latest_shipment_date,
							cn.name AS commodity_country_name
						FROM contract c
						LEFT JOIN contractresource r on r.contract_id = c.id
						LEFT JOIN commodity cm on cm.id = r.commodity_id
						LEFT JOIN country cn on cn.id = cm.country_id
						LEFT JOIN contract_shipment_event e ON e.subevent_type = 211 
							AND CASE WHEN c.role_id = 1 THEN  e.contractresource_id = r.id ELSE e.contractresource_id = r.counterparty_resource END
						LEFT JOIN bl_resource_mapping m on m.resource_id = r.id
						LEFT JOIN ladingbill l on l.id = m.bl_id
						GROUP BY r.id
					)e
				)f
			)dpo ON dpo.resource_id = r.id
			LEFT JOIN(
					select contractresource_id,min(update_date) as event_date from resource_component_history 
					WHERE dd_id is not null and event_id is null and component_id =2
					GROUP BY contractresource_id
			) dr ON dr.contractresource_id = r.id
		)c WHERE  last_day IS NOT NULL		
	)d
	GROUP BY d.contract_id
) ciq ON ciq.contract_id= c.id
LEFT JOIN (	
	SELECT 
		contract_id,
		status_name
	FROM (
		SELECT 
			s.name AS status_name,
			c.contract_id
		FROM contract_invoice i
		LEFT JOIN item s ON s.id = i.invoice_status_id
		LEFT JOIN item t ON t.id = i.invoice_type_id
		LEFT JOIN contract_invoice_detail ivd on ivd.invoice_id = i.id
		LEFT JOIN contract_cost c ON c.id = ivd.cost_id
		WHERE t.name = 'Final Invoice'
		ORDER BY i.create_date
	)i
	GROUP BY i.contract_id
) i ON i.contract_id = c.id
LEFT JOIN(
    SELECT
				ccr.contract_id as 'CPORT_ID',
        TRIM(
            GROUP_CONCAT(`port`.`name` SEPARATOR '/')
        ) AS 'DISPORT'
    FROM
        disport_declaration
    LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
    LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id
    LEFT JOIN contractresource ccr ON contractresource.counterparty_resource = ccr.id
    GROUP BY
        ccr.contract_id ) port ON port.CPORT_ID = c.id
LEFT JOIN(
    SELECT
				contractresource.contract_id as 'CPORT_ID',
        TRIM(
            GROUP_CONCAT(`port`.`name` SEPARATOR '/')
        ) AS 'DISPORT'
    FROM
        disport_declaration
    LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
    LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id
    GROUP BY
        contractresource.contract_id ) sport ON sport.CPORT_ID = c.id
WHERE c.status_id NOT IN ('8','9','10','11','12','13')