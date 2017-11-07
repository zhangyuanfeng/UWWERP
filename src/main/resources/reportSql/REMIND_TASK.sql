SELECT
	c.id,
	c.contract_id as contractRef,
	cr.resourceRef,
	cr.exportContractRef,
	cr.blDate,
	cr.vesselName,
	IFNULL(ciq.ciq_status, 'Normal') as ciqStatus,
	DATE_FORMAT(str_to_date(ciq.norDate, '%Y-%m-%d'),'%Y-%m-%d') as norDate,
	DATE_FORMAT(str_to_date(ciq.last_day, '%Y-%m-%d'),'%Y-%m-%d') as ciqDueDate,
	DATE_FORMAT(str_to_date(ciq.disportDate, '%Y-%m-%d'),'%Y-%m-%d') as ciqReceivedDate,
	i.status_name AS finalInvoiceStatus,
	cq.final_inv_warning AS finalInvWarning,
	cq.final_inv_due_date AS finalInvDueDate,
	ic.import_inv_warning AS importInvWarning,
	ec.export_inv_warning AS exportInvWarning,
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
LEFT JOIN (
	SELECT 
		iv.contract_id,
		GROUP_CONCAT(DISTINCT iv.final_inv_status SEPARATOR ' / ') AS final_inv_warning,
		GROUP_CONCAT(DISTINCT iv.inv_due_date SEPARATOR ' / ') AS final_inv_due_date
	FROM (
		SELECT 
			rd.contract_id,
			rd.resource_id,
			rd.today,
			rd.inv_due_date,	
			CASE WHEN rd.inv_due_date IS NULL OR rd.today <= rd.inv_due_date THEN
				CASE WHEN rd.final_inv_date IS NULL THEN 'In OF Date Not Completed' ELSE 'In OF Date Completed' END 
			ELSE
				CASE WHEN rd.final_inv_date IS NULL THEN 'Out OF Date Not Completed' 
				ELSE
					CASE WHEN rd.final_inv_date > rd.inv_due_date THEN 'Out OF Date Completed' ELSE 'In OF Date Completed' END
				END
			END final_inv_status

		FROM(
			SELECT
				c.id AS contract_id,
				r.id AS resource_id,
				CASE 
					WHEN ci.ciq_date IS NULL AND qi.qp_date IS NULL THEN NULL
					WHEN ci.ciq_date IS NOT NULL AND qi.qp_date IS NULL THEN 
							CASE WHEN c.role_id = 1 THEN DATE_ADD(ci.ciq_date, INTERVAL 9 DAY) 
							ELSE DATE_ADD(ci.ciq_date, INTERVAL 6 DAY) END
					WHEN ci.ciq_date IS NULL AND qi.qp_date IS NOT NULL THEN 
							CASE WHEN c.role_id = 1 THEN  DATE_ADD(qi.qp_date, INTERVAL 9 DAY) 
							ELSE DATE_ADD(qi.qp_date, INTERVAL 6 DAY) END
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
				-- 资源的CIQ情况
				SELECT
					contractresource_id,
					DATE(MAX(update_date)) AS ciq_date
				FROM resource_component_history
				WHERE dd_id IS NOT NULL AND event_id IS NULL AND component_id = 2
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
					DATE(MAX(h.update_time)) AS final_inv_date,
					c.contractresource_id
				FROM contract_invoice i
				LEFT JOIN contract_invoice_detail d ON d.invoice_id = i.id
				LEFT JOIN contract_cost c ON c.id = d.cost_id
				LEFT JOIN contract_invoice_history h ON h.contract_invoice_id = i.id
				LEFT JOIN item s ON s.id = h.invoice_status_id
				WHERE h.invoice_type_id = 156	AND s.`name` = 'Pending Approval'
				GROUP BY c.contractresource_id
			) ii ON ii.contractresource_id = r.id
		) rd
	) iv
	GROUP BY iv.contract_id
) cq ON cq.contract_id = c.id
LEFT JOIN (
	-- import
	SELECT 
		it.contract_id,
		GROUP_CONCAT(DISTINCT it.import_inv_status SEPARATOR ' / ') AS import_inv_warning,
		GROUP_CONCAT(DISTINCT it.import_inv_due_date SEPARATOR ' / ') AS import_inv_due_date
	FROM (
		SELECT
			ii.contract_id,
			ii.invoice_ref,
			ii.import_inv_due_date,
			CASE WHEN ii.import_inv_due_date IS NULL OR today <= ii.import_inv_due_date THEN
						CASE WHEN ii.inv_complete_date IS NULL THEN 'In OF Date Not Completed' ELSE 'In OF Date Completed' END
					ELSE
						CASE WHEN ii.inv_complete_date IS NULL THEN 'Out OF Date Not Completed'
						ELSE
							CASE WHEN ii.inv_complete_date > ii.import_inv_due_date  THEN 'Out OF Date Completed' ELSE 'In OF Date Completed' END
						END
					END import_inv_status
		FROM  (
			SELECT
				c.id AS contract_id,
				i.invoice_ref,
				iah.inv_approve_date,
				DATE_ADD(iah.inv_approve_date ,INTERVAL 6 DAY) AS import_inv_due_date,
				CURDATE() as today,
				ich.inv_complete_date
			FROM contract c
			LEFT JOIN contractresource r ON  c.id = r.contract_id
			LEFT JOIN contract_cost co ON CASE WHEN co.contractresource_id IS NULL THEN co.contract_id = c.id ELSE co.contractresource_id = r.id END
			LEFT JOIN contract_invoice_detail d ON co.id = d.cost_id
			LEFT JOIN  contract_invoice i ON d.invoice_id = i.id
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_approve_date
				FROM contract_invoice_history h
				LEFT JOIN item s ON s.id = h.invoice_status_id
				WHERE s.`name` = 'Pending Approval'
				GROUP BY h.contract_invoice_id
			) iah ON iah.contract_invoice_id = i.id
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_complete_date
				FROM contract_invoice_history h
				LEFT JOIN item s ON s.id = h.invoice_status_id
				WHERE s.`name` = 'Completed' OR s.`name` = 'Customer Confirmed'
				GROUP BY h.contract_invoice_id
			) ich ON ich.contract_invoice_id = i.id
			WHERE c.role_id = 1
		) ii
	)it
	GROUP BY it.contract_id
) ic ON ic.contract_id = c.id AND c.role_id = 1
LEFT JOIN (
	-- export
	SELECT 
		it.contract_id,
		GROUP_CONCAT(DISTINCT it.export_inv_status SEPARATOR ' / ') AS export_inv_warning,
		GROUP_CONCAT(DISTINCT it.export_inv_due_date SEPARATOR ' / ') AS export_inv_due_date
	FROM (
		SELECT
			ii.contract_id,
			ii.invoice_ref,
			ii.export_inv_due_date,
			CASE WHEN ii.export_inv_due_date IS NULL OR today <= ii.export_inv_due_date THEN
				CASE WHEN ii.inv_complete_date IS NULL THEN 'In OF Date Not Completed' ELSE 'In OF Date Completed' END
			ELSE
				CASE WHEN ii.inv_complete_date IS NULL THEN 'Out OF Date Not Completed' 
				ELSE
					CASE WHEN ii.inv_complete_date > ii.export_inv_due_date THEN 'Out OF Date Completed' ELSE 'In OF Date Completed' END
				END
			END export_inv_status

		FROM  (
			SELECT
				c.id AS contract_id,
				i.invoice_ref,
				iah.inv_approve_date,
				DATE_ADD(iah.inv_approve_date ,INTERVAL 14 DAY) AS export_inv_due_date,
				CURDATE() as today,
				ich.inv_complete_date
			FROM contract c
			LEFT JOIN contractresource r ON  c.id = r.contract_id
			LEFT JOIN contract_cost co ON CASE WHEN co.contractresource_id IS NULL THEN co.contract_id = c.id ELSE co.contractresource_id = r.id END
			LEFT JOIN contract_invoice_detail d ON co.id = d.cost_id
			LEFT JOIN  contract_invoice i ON d.invoice_id = i.id
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_approve_date
				FROM contract_invoice_history h
				LEFT JOIN item s ON s.id = h.invoice_status_id
				WHERE s.`name` = 'Pending Approval'
				GROUP BY h.contract_invoice_id
			) iah ON iah.contract_invoice_id = i.id
			LEFT JOIN (
				SELECT 
					h.contract_invoice_id,
					DATE(MAX(h.update_time)) AS inv_complete_date
				FROM contract_invoice_history h
				LEFT JOIN item s ON s.id = h.invoice_status_id
				WHERE s.`name` = 'Completed' OR s.`name` = 'Customer Confirmed'
				GROUP BY h.contract_invoice_id
			) ich ON ich.contract_invoice_id = i.id
			WHERE c.role_id = 2
		) ii
	)it
	GROUP BY it.contract_id
) ec ON ec.contract_id = c.id AND c.role_id = 2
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