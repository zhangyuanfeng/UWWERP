SELECT
	c.contract_id AS 'Ref',
	cs.status_name AS 'Status',
	itm. NAME AS 'ContractRole',
	co.company_code AS 'Counterparty',
	rr.resourceRef AS 'ContractResourceRef',
	cr.commodityName AS 'Commodity',
	cr.quantity AS 'Quantity',
	cr.priceShortForm AS 'Price',
	u.userid AS 'OperationUser',
	c.offer_date AS 'OfferDate',
	c.create_time AS 'createDate'
FROM
	contract c
LEFT JOIN contract_status cs ON cs.id = c.status_id
LEFT JOIN item itm ON itm.id = c.role_id
LEFT JOIN `user` u ON u.id = c.operation_user_id
LEFT JOIN company co ON co.id = c.counterparty_id
LEFT JOIN company_team ct ON ct.id = c.cost_center
LEFT JOIN (
	SELECT
		contract_id,
		group_concat(s. NAME SEPARATOR '/') AS NAME
	FROM
		contract_shipment_event con
	LEFT JOIN ship s ON s.id = con.vessel_id
	WHERE
		con.event_id = 170
	GROUP BY
		contract_id
) cse ON cse.contract_id = c.id
LEFT JOIN item ie ON ie.id = c.contract_type_id
LEFT JOIN (
	SELECT
		r.contract_id,
		group_concat(
			CASE ctr.role_id
			WHEN 1 THEN
				r.resource_ref
			ELSE
				cont.resource_ref
			END SEPARATOR '/'
		) AS resourceRef
	FROM
		contractresource AS r
	LEFT JOIN contract ctr ON ctr.id = r.contract_id
	LEFT JOIN contractresource cont ON cont.id = r.counterparty_resource
	GROUP BY
		r.contract_id
) AS rr ON rr.contract_id = c.id
LEFT JOIN (
	SELECT
		r.contract_id,
		group_concat(m.`name` SEPARATOR '/') AS commodityName,
		SUM(quantity) AS quantity,
		group_concat(
			r.price_short_form SEPARATOR '/'
		) AS priceShortForm,
		cu. NAME,
		group_concat(
			CONCAT(
				DATE_FORMAT(r.laycan_start_date, '%m%d'),
				'-',
				DATE_FORMAT(laycan_end_date, '%m%d')
			) SEPARATOR '/'
		) AS laycan
	FROM
		contractresource AS r
	LEFT JOIN commodity m ON m.id = r.commodity_id
	LEFT JOIN country cu ON cu.id = m.country_id
	GROUP BY
		r.contract_id
) AS cr ON cr.contract_id = c.id
WHERE
	(
		CASE
		WHEN cs.status_name = 'Contract Draft' THEN
			c.create_by = '1'
		ELSE
			cs.status_name LIKE 'Contract%'
		END
	)
UNION
	SELECT
		c.contract_id AS 'Ref',
		cs.status_name AS 'Status',
		it. NAME AS 'ContractRole',
		co.company_code AS 'Counterparty',
		rr.contractResourceRef AS 'ContractResourceRef',
		cr.commodity AS 'Commodity',
		cr.quantity AS 'Quantity',
		cr.priceShortForm AS 'Price',
		u.userid AS 'OperationUser',
		c.offer_date AS 'OfferDate',
		c.create_time AS 'createDate'
	FROM
		contract c
	LEFT JOIN item it ON it.id = c.role_id
	LEFT JOIN contract_status cs ON cs.id = c.status_id
	LEFT JOIN `user` u ON u.id = c.operation_user_id
	LEFT JOIN company co ON co.id = c.offer_counterparty_id
	LEFT JOIN (
		SELECT
			r.contract_id,
			group_concat(r.resource_ref SEPARATOR '/') AS contractResourceRef
		FROM
			contractresource AS r
		GROUP BY
			r.contract_id
	) AS rr ON rr.contract_id = c.id
	LEFT JOIN (
		SELECT
			r.contract_id,
			group_concat(m.`name` SEPARATOR '/') AS commodity,
			SUM(quantity) AS quantity,
			group_concat(
				r.price_short_form SEPARATOR '/'
			) AS priceShortForm,
			r.id
		FROM
			contractresource AS r
		LEFT JOIN commodity m ON m.id = r.commodity_id
		LEFT JOIN item i ON i.id = m.group_id
		GROUP BY
			r.contract_id
	) AS cr ON cr.contract_id = c.id