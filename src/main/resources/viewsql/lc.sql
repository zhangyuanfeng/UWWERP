SELECT
letterofcredit.id AS 'lcId',
	statusitem. NAME AS 'lxStatus',
	settlementitem. NAME AS 'settlementTimes',
	ref.resource_ref AS 'resourceRef',
	ref.contract_id AS 'contractRef',
	letterofcredit.lc_reference AS 'lcNo',
	letterofcredit.lc_date AS 'lcDate',
	beneficiarycompany.company_code AS 'beneficiary',
	counterCompanyCodecompany.company_code AS 'counterCompanyCode',
	ref.`name` AS 'commodity',
	lm.provisional_price AS 'price',
	lcquantity.quantity AS 'quantity',
	letterofcredit.lc_amount AS 'amount',
	issuingBankcompany.company_code AS 'issuingBank',
	letterofcredit.expiry_date AS 'expiryDate',
letterofcredit.doc_recive_date AS 'documentsPresentationDate',
	letterofcredit.due_date AS 'docPresentationDate',
	ref.operationuser AS 'finaceOperater',
	ref.team_name AS 'group'
FROM
	letterofcredit
LEFT JOIN lc_resource_mapping lm ON letterofcredit.id = lm.lc_id	
LEFT JOIN item statusitem ON statusitem.id = letterofcredit.status_id
LEFT JOIN item settlementitem ON settlementitem.id = letterofcredit.settlement_times
LEFT JOIN (
	SELECT
		lc_resource_mapping.lc_id,
		cc.resource_ref,
		cc.contract_id,
cc.commodity_id AS commodity_id,
		cc.`name`,
cc.operationuser_id,
		cc.operationuser,
cc.team_id,
		cc.team_name
	FROM
		lc_resource_mapping
	LEFT JOIN (
		SELECT
			contractresource_commodity.id,
			contractresource_commodity.resource_ref,
			contract.contract_id,
			contractresource_commodity.commodity_id,
			contractresource_commodity.`name`,		
			`user`.id AS operationuser_id,
			`user`.userid AS operationuser,
			company_team.id AS team_id,
			company_team.team_name
		FROM
			contract
		LEFT JOIN (
			SELECT
				contractresource.*, commodity.`name`
			FROM
				contractresource
			LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
		) contractresource_commodity ON contractresource_commodity.contract_id = contract.id
		LEFT JOIN company_team ON company_team.id = contract.cost_center
		LEFT JOIN `user` ON `user`.id = contract.operation_user_id		
	) cc ON cc.id = lc_resource_mapping.resource_id
) AS ref ON ref.lc_id = letterofcredit.id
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
WHERE 1=1