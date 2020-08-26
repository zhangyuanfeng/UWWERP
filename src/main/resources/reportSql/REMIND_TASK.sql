SELECT distinct c.id,
	c.contract_id as contractRef,
	company_team.team_name as profitTeam,
	cr.resourceRef,
	cr.exportContractRef,
	cr.bl_date,
	cr.vesselName,
	IFNULL(ciq.ciq_status, 'Normal') as ciqStatus,
	DATE_FORMAT(str_to_date(ciq.norDate, '%Y-%m-%d'),'%Y-%m-%d') as norDate,
	DATE_FORMAT(str_to_date(ciq.last_day, '%Y-%m-%d'),'%Y-%m-%d') as ciqDueDate,
	DATE_FORMAT(str_to_date(ciq.disportDate, '%Y-%m-%d'),'%Y-%m-%d') as ciqReceivedDate,
	i.status_name AS finalInvoiceStatus,
	cq.final_inv_warning AS finalInvWarning,
	cq.final_inv_due_date AS finalInvDueDate,
	company.company_code AS couterParty, 
	port.DISPORT AS disport,
	user.userid AS operator, report_comment.key_comment AS comment
FROM
	contract c
LEFT JOIN company_team on company_team.id = c.profit_center_id
LEFT JOIN company ON company.id = c.counterparty_id
LEFT JOIN user on user.id = c.operation_user_id
LEFT JOIN (	
	SELECT
		c.id AS contractId,
		GROUP_CONCAT(DISTINCT (CASE WHEN c.role_id = 1 THEN r.resource_ref ELSE cr.resource_ref END) SEPARATOR ' / ') resourceRef,
		GROUP_CONCAT(DISTINCT (CASE WHEN c.role_id = 1 THEN cc.contract_id ELSE NULL END) SEPARATOR ' / ')  exportContractRef,
		GROUP_CONCAT(DISTINCT r.ship SEPARATOR ' / ')  vesselName , MIN(l.issue_date) AS bl_date
	FROM contract c
	LEFT JOIN contractresource r on r.contract_id = c.id
	LEFT JOIN bl_resource_mapping m on m.resource_id = r.id
	LEFT JOIN ladingbill l on l.id = m.bl_id
	LEFT JOIN contractresource cr on CASE WHEN c.role_id = 1 THEN cr.counterparty_resource = r.id ELSE cr.id = r.counterparty_resource END
	LEFT JOIN contract cc on cc.id = cr.contract_id	
	WHERE c.status_id NOT IN ('8','9','10','11','12','13','24','1','3','7')
	GROUP BY c.id
) cr ON cr.contractId = c.id
LEFT JOIN (
	SELECT
		contract_id,bl_date,
		GROUP_CONCAT(last_day SEPARATOR ' / ') last_day,
		norDate,
		GROUP_CONCAT(ciq_status SEPARATOR ' / ') ciq_status,
		GROUP_CONCAT(disportDate SEPARATOR ' / ') disportDate
	FROM (
		SELECT
			contract_id,
			resource_id,
			last_day,bl_date,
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
						ELSE '逾期录入'  
						END
					END		
			END ciq_status
		FROM (
			SELECT
				r.contract_id AS contract_id,
				r.id AS resource_id,bl_date,
				CURDATE() as today,
				DATE_ADD(IFNULL(dpo.event_date,dpo.other_date),INTERVAL IFNULL(c.ciq_due_date,55) DAY) AS last_day,
				DATE_SUB(DATE_ADD(IFNULL(dpo.event_date,dpo.other_date),INTERVAL IFNULL(c.ciq_due_date,55) DAY),INTERVAL 15 DAY)  AS	seven_day,
				dpo.event_date AS norDate,
				dr.event_date	AS disportDate		
			FROM contractresource r 
			LEFT JOIN contract c on r.contract_id = c.id
			LEFT JOIN(	
				SELECT
					f.resource_id,f.bl_date,event_date,other_date
				FROM (
					SELECT
						resource_id,
						event_date,bl_date,
						CASE 
							WHEN issue_date IS NOT NULL THEN issue_date
							ELSE NULL
						END other_date
					FROM (
						SELECT
							r.id AS resource_id,
							e.event_time AS event_date,
							MIN(l.issue_date) AS bl_date,
							date(MIN(DATE_ADD(l.issue_date,INTERVAL cn.shipday DAY))) AS issue_date
						FROM contractresource r 
						LEFT JOIN (select e.contractresource_id,date(MIN(e.event_time)) AS event_time 
						FROM contract_shipment_event e 
						WHERE  e.subevent_type = 211 GROUP BY e.contractresource_id ) e 
						on e.contractresource_id = r.id or e.contractresource_id = r.counterparty_resource
						LEFT JOIN bl_resource_mapping m on m.resource_id = r.id
						LEFT JOIN ladingbill l on l.id = m.bl_id
						LEFT JOIN `port`  on `port`.id = l.loading_port
						LEFT JOIN country cn on cn.id = `port`.country_id
						GROUP BY r.id
					)e
				)f
			)dpo ON dpo.resource_id = r.id
			LEFT JOIN(
					select contractresource_id,min(create_time) as event_date from resource_component 
					WHERE (component_value_stage like '%|FTZ%' OR component_value_stage like '%|Disport%') and component_id not in (4,8) and value is not null
					GROUP BY contractresource_id
			) dr ON dr.contractresource_id = r.id
		WHERE c.status_id NOT IN ('8','9','10','11','12','13','24','1','3','7')		
		)c WHERE  last_day IS NOT NULL 
	)d
	GROUP BY d.contract_id
) ciq ON ciq.contract_id= c.id
LEFT JOIN (	
	SELECT 
		contract_id,
		GROUP_CONCAT(DISTINCT status_name SEPARATOR ' / ') AS status_name
	FROM (
		SELECT 
			s.name AS status_name,
			c.contract_id
		FROM contract_invoice i
		LEFT JOIN item s ON s.id = i.invoice_status_id
		LEFT JOIN item t ON t.id = i.invoice_type_id
		LEFT JOIN contract_invoice_detail ivd on ivd.invoice_id = i.id
		LEFT JOIN contract_cost c ON c.id = ivd.cost_id
		WHERE t.name = 'Final Invoice' and s.name not in('Draft', 'Cancel')
		ORDER BY i.create_date
	)i
	GROUP BY i.contract_id
) i ON i.contract_id = c.id
LEFT JOIN (
	SELECT 
		iv.contract_id,
		GROUP_CONCAT(DISTINCT iv.final_inv_status SEPARATOR ' / ') AS final_inv_warning,
		GROUP_CONCAT(DISTINCT DATE_FORMAT(iv.inv_due_date,'%Y-%m-%d') SEPARATOR ' / ') AS final_inv_due_date
	FROM (
		SELECT 
			rd.contract_id,
			rd.resource_id,
			rd.today,
			rd.inv_due_date,	
			CASE WHEN rd.final_invoice IS NOT NULL THEN '无需开票' 
			 WHEN (rd.inv_due_date IS NULL OR rd.today <= rd.inv_due_date) AND rd.final_inv_date IS NULL THEN '未开票'
			 WHEN (rd.inv_due_date IS NULL OR rd.today <= rd.inv_due_date) AND rd.final_inv_date IS NOT NULL THEN '正常开票' 
			 WHEN rd.final_inv_date IS NULL THEN '逾期未开票' 
			 WHEN rd.final_inv_date > rd.inv_due_date THEN '逾期开票' 
			ELSE '正常开票' END final_inv_status
		FROM(
			SELECT
				c.id AS contract_id,
				r.id AS resource_id,
				r.final_invoice AS final_invoice,
				CASE 
					WHEN ci.ciq_date IS NULL THEN NULL
					WHEN qi.qp_date IS NULL THEN 
							CASE WHEN c.role_id = 1 THEN DATE_ADD(ci.ciq_date, INTERVAL 9 DAY) 
							ELSE DATE_ADD(ci.ciq_date, INTERVAL 6 DAY) END
					WHEN ci.ciq_date > qi.qp_date THEN 
							CASE WHEN c.role_id = 1 THEN DATE_ADD(ci.ciq_date,INTERVAL 9 DAY) 
							ELSE DATE_ADD(ci.ciq_date, INTERVAL 6 DAY) END
					ELSE 
							CASE WHEN c.role_id = 1 THEN DATE_ADD(qi.qp_date, INTERVAL 9 DAY) 
							ELSE DATE_ADD(qi.qp_date, INTERVAL 6 DAY) END
				END inv_due_date,
				ii.final_inv_date,
				CURDATE() as today
			FROM contractresource r
			LEFT JOIN contract c ON c.id = r.contract_id
			LEFT JOIN (
					select contractresource_id,min(create_time) as ciq_date from resource_component 
					WHERE (component_value_stage like '%|FTZ%' OR component_value_stage like '%|Disport%') and component_id not in (4,8) and value is not null
					GROUP BY contractresource_id
			)ci ON ci.contractresource_id = r.id
			LEFT JOIN (
				SELECT
					contract_resource_id,
					DATE(MAX(qp_end_time)) AS qp_date
				FROM contract_resource_forcast
				GROUP BY contract_resource_id
			)qi ON qi.contract_resource_id = r.id
			LEFT JOIN (	
				SELECT					
					MIN(i.create_time) AS final_inv_date,
					c.contractresource_id
				FROM contract_invoice i
				LEFT JOIN contract_invoice_detail d ON d.invoice_id = i.id
				LEFT JOIN contract_cost c ON c.id = d.cost_id				
				LEFT JOIN item s ON s.id = i.invoice_status_id
				LEFT JOIN item t ON t.id = i.invoice_type_id
				WHERE t.name = 'Final Invoice'	AND s.name not in('Draft', 'Cancel')
				GROUP BY c.contractresource_id
			) ii ON ii.contractresource_id = r.id
		WHERE c.status_id NOT IN ('8','9','10','11','12','13','24','1','3','7')		
		) rd
	) iv
	GROUP BY iv.contract_id
) cq ON cq.contract_id = c.id
LEFT JOIN(
    SELECT
				ccr.contract_id as 'CPORT_ID',contractresource.contract_id as 'SPORT_ID',
        TRIM(
            GROUP_CONCAT(`port`.`name` SEPARATOR '/')
        ) AS 'DISPORT'
    FROM
        disport_declaration
    LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
    LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id 
    LEFT JOIN contractresource ccr ON contractresource.counterparty_resource = ccr.id 
    GROUP BY contractresource.contract_id ) port ON port.CPORT_ID = c.id OR port.SPORT_ID = c.id
LEFT JOIN report_comment ON report_name = 'Remind Task' AND key_name = concat(c.contract_id,cr.resourceRef)
WHERE c.status_id NOT IN ('8','9','10','11','12','13','24','1','3','7') AND c.profit_center_id != 41
AND (cq.final_inv_warning like '%逾期未开票%' OR (cq.final_inv_warning like '%未开票%' AND ciq.ciq_status like '%Due%') ) 