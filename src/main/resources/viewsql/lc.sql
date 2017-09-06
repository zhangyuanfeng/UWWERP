SELECT
	letterofcredit.id AS 'lcId',
	letterofcredit.lc_reference AS 'lcNo',
	letterofcredit.lc_date AS 'lcDate',
	letterofcredit.lc_amount AS 'amount',
	letterofcredit.actual_lc_expiry_date AS 'expiryDate',
	letterofcredit.doc_recive_date AS 'documentsPresentationDate',
	letterofcredit.due_date AS 'docPresentationDate',
	letterofcredit.create_time AS 'keyinDate',
	letterofcredit.update_time AS 'updateDate',
	statusitem. NAME AS 'lxStatus',
	settlementitem. NAME AS 'settlementTimes',
	beneficiarycompany.company_code AS 'beneficiary',
	counterCompanyCodecompany.company_code AS 'counterCompanyCode',
	issuingBankcompany.company_code AS 'issuingBank',

	AResourceR.commodity_name AS 'commodity',
	AResourceR.resource_ref AS 'resourceRef',
	AResourceR.provisional_price AS 'price',
	AResourceR.contract_id AS 'contractRef',
	AResourceR.userid AS 'finaceOperater',
	AResourceR.team_name AS 'group',
	AResourceR.payment_due_date AS 'latestLCIssueDate',
	
	mvt.vessel_movement AS 'vesselMovement',
	lcquantity.quantity AS 'quantity'

FROM
	letterofcredit
LEFT JOIN item statusitem ON statusitem.id = letterofcredit.status_id
LEFT JOIN item settlementitem ON settlementitem.id = letterofcredit.settlement_times
LEFT JOIN company beneficiarycompany ON beneficiarycompany.id = letterofcredit.applicant
LEFT JOIN company counterCompanyCodecompany ON counterCompanyCodecompany.id = letterofcredit.counterparty_id
LEFT JOIN company issuingBankcompany ON issuingBankcompany.id = letterofcredit.issue_bank_id
LEFT JOIN (
	SELECT
		lrm.lc_id,
		GROUP_CONCAT(
			CASE c.role_id
			WHEN 1 THEN
				cr.resource_ref
			ELSE
				cont.resource_ref
			END SEPARATOR '/'
		) AS resource_ref,
		group_concat(
			lrm.provisional_price SEPARATOR '/'
		) AS provisional_price,
		group_concat(
			cm.`name` SEPARATOR '/'
		) AS commodity_name,
		c.contract_id,
		c.payment_due_date,
		c.payment_term_id,
		ct.team_name,
		u.userid 
	FROM
		lc_resource_mapping lrm
	LEFT JOIN contractresource cr ON lrm.resource_id = cr.id
	LEFT JOIN contractresource cont ON cont.id = cr.counterparty_resource
	LEFT JOIN commodity cm ON cm.id = cr.commodity_id
	LEFT JOIN contract c on c.id = cr.contract_id
	LEFT JOIN company_team ct ON ct.id = c.cost_center
	LEFT JOIN `user` u ON u.id = c.operation_user_id

	GROUP BY
		lrm.lc_id
	ORDER BY
		lrm.lc_id
) AResourceR ON AResourceR.lc_id = letterofcredit.id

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
	SELECT
		l.`lc_id`,		
		GROUP_CONCAT(
			cs.vessel_movement SEPARATOR '/'
		) vessel_movement
	FROM
		`lc_resource_mapping` l
	LEFT OUTER JOIN (
		SELECT
			r.`id`,
			s.`event_id`,
			CASE
		WHEN s.vessel_movement IS NOT NULL THEN
			s.vessel_movement
		WHEN r.laycan_end_date IS NOT NULL THEN
			CONCAT(
				'Latest Laycan Date ',
				DATE_FORMAT(
					r.laycan_end_date,
					'%Y-%m-%d'
				)
			)
		WHEN r.latest_shipment_date IS NOT NULL THEN
			CONCAT(
				'Latest Shipment Date ',
				DATE_FORMAT(
					r.latest_shipment_date,
					'%Y-%m-%d'
				)
			)
		ELSE
			''
		END vessel_movement
		FROM
			`contractresource` r
		LEFT OUTER JOIN (
			SELECT
				e.`contractresource_id`,
				e.`event_id`,
				CONCAT(
					e.`detail`,
					' ',
					DATE_FORMAT(e.`event_time`, '%Y-%m-%d')
				) vessel_movement
			FROM
				(
					SELECT
						MAX(`id`) id
					FROM
						`contract_shipment_event` WHERE event_id = 224
					GROUP BY
						`contractresource_id`
				) g
			LEFT OUTER JOIN `contract_shipment_event` e ON e.`id` = g.id
		) s ON s.contractresource_id = r.`id`
		ORDER BY
			r.`id`
	) cs ON cs.id = l.resource_id
	GROUP BY
		l.`lc_id`
) mvt ON mvt.lc_id = letterofcredit.id
WHERE	1 = 1 