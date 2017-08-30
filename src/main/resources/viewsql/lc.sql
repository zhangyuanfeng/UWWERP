SELECT
  letterofcredit.id AS 'lcId',
	statusitem. NAME AS 'lxStatus',
	settlementitem. NAME AS 'settlementTimes',
	AResourceR.resource_ref AS 'resourceRef',
	ref.contract_id AS 'contractRef',
	mvt.vessel_movement AS 'vesselMovement',
	ref.payment_due_date AS 'latestLCIssueDate',
	letterofcredit.lc_reference AS 'lcNo',
	letterofcredit.lc_date AS 'lcDate',
	beneficiarycompany.company_code AS 'beneficiary',
	counterCompanyCodecompany.company_code AS 'counterCompanyCode',
	ref.`name` AS 'commodity',
	AResourceR.provisional_price AS 'price',
	lcquantity.quantity AS 'quantity',
	letterofcredit.lc_amount AS 'amount',
	issuingBankcompany.company_code AS 'issuingBank',
	letterofcredit.actual_lc_expiry_date AS 'expiryDate',
    letterofcredit.doc_recive_date AS 'documentsPresentationDate',
	letterofcredit.due_date AS 'docPresentationDate',
	ref.operationuser AS 'finaceOperater',
	ref.team_name AS 'group',
	letterofcredit.create_time AS 'keyinDate',
	letterofcredit.update_time AS 'updateDate'
FROM
	letterofcredit
LEFT JOIN item statusitem ON statusitem.id = letterofcredit.status_id
LEFT JOIN item settlementitem ON settlementitem.id = letterofcredit.settlement_times
LEFT JOIN (
	SELECT
		lc_resource_mapping.lc_id,
		cc.contract_id,
    cc.commodity_id AS commodity_id,
		cc.`name`,
	cc.payment_term_id, cc.payment_due_date,
    cc.operationuser_id,
		cc.operationuser,
    cc.team_id,
		cc.team_name
	FROM
		lc_resource_mapping
	LEFT JOIN (
		SELECT
			contractresource_commodity.id,
			contract.contract_id,
			contractresource_commodity.commodity_id,
			contractresource_commodity.`name`,
			`payment_term_id`,
			`payment_due_date`,
			`user`.id AS operationuser_id,
			`user`.userid AS operationuser,
			company_team.id AS team_id,
			company_team.team_name
		FROM
			contract
		LEFT JOIN (
			SELECT
				contractresource.*,
        group_concat(commodity.`name` separator '/') as `name`
			FROM
				contractresource
			LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
       GROUP BY contractresource.contract_id
		) contractresource_commodity ON contractresource_commodity.contract_id = contract.id
		LEFT JOIN company_team ON company_team.id = contract.cost_center
		LEFT JOIN `user` ON `user`.id = contract.operation_user_id	
	) cc ON cc.id = lc_resource_mapping.resource_id
   GROUP BY lc_resource_mapping.lc_id
) AS ref ON ref.lc_id = letterofcredit.id
LEFT JOIN (
      SELECT lrm.lc_id,GROUP_CONCAT(
				case ctr.role_id when 1 THEN cr.resource_ref  else cont.resource_ref END separator '/')  AS resource_ref,
				group_concat(lrm.provisional_price separator '/')  as provisional_price
				FROM lc_resource_mapping lrm 
				LEFT JOIN contractresource cr  ON lrm.resource_id = cr.id 
				LEFT JOIN contract ctr on ctr.id = cr.contract_id  
				LEFT JOIN contractresource cont on cont.id=cr.counterparty_resource 
				GROUP BY lrm.lc_id ORDER BY cr.id
) AResourceR ON AResourceR.lc_id=letterofcredit.id
LEFT JOIN company beneficiarycompany ON beneficiarycompany.id = letterofcredit.applicant
LEFT JOIN company counterCompanyCodecompany ON counterCompanyCodecompany.id = letterofcredit.counterparty_id
LEFT JOIN company issuingBankcompany ON issuingBankcompany.id = letterofcredit.issue_bank_id
LEFT JOIN (
	SELECT
		SUM(
			lc_resource_mapping.qunatity
		) AS quantity,
		lc_resource_mapping.lc_id
	FROM
		lc_resource_mapping
	GROUP BY
		lc_resource_mapping.lc_id
) lcquantity ON lcquantity.lc_id = letterofcredit.id
LEFT JOIN (
	SELECT l.`lc_id`, MAX(cs.event_id) event_id, GROUP_CONCAT(cs.vessel_movement SEPARATOR '/') vessel_movement
	FROM `lc_resource_mapping` l 
	LEFT OUTER JOIN (
		SELECT r.`id`, s.`event_id`, 
			CASE WHEN s.vessel_movement IS NOT NULL THEN s.vessel_movement 
			WHEN r.laycan_end_date IS NOT NULL THEN CONCAT('Latest Laycan Date ', DATE_FORMAT(r.laycan_end_date , '%Y-%m-%d'))
			WHEN r.latest_shipment_date IS NOT NULL THEN CONCAT('Latest Shipment Date ', DATE_FORMAT(r.latest_shipment_date , '%Y-%m-%d')) 
			ELSE '' END vessel_movement
		FROM `contractresource` r
		LEFT OUTER JOIN (
			SELECT e.`contractresource_id`, e.`event_id`, CONCAT(e.`detail`, ' ',DATE_FORMAT(e.`event_time`, '%Y-%m-%d')) vessel_movement
			FROM (SELECT MAX(`id`) id FROM `contract_shipment_event` GROUP BY `contractresource_id`) g
		LEFT OUTER JOIN `contract_shipment_event` e ON e.`id` = g.id
		) s ON s.contractresource_id = r.`id`
		ORDER BY r.`id`
	) cs ON cs.id = l.resource_id
	GROUP BY l.`lc_id`
) mvt ON mvt.lc_id = letterofcredit.id
WHERE 1=1