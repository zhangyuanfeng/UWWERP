SELECT
	crf.contract_resource_id AS 'contractResourceId',
	cr.short_name AS 'shortName',
	CASE
WHEN cr.resource_ref LIKE 'P%' THEN
	CONCAT(
		'20',
		substring(cr.resource_ref, 2, 4)
	)
ELSE
	cr.resource_ref
END AS 'qpDate',
 cr.quantity AS 'quantity',
 cr.role_id AS 'roleId'
FROM
	contract_resource_forcast crf
LEFT JOIN (
	SELECT
		contractresource.id,
		contractresource.resource_ref,
		commodity.id AS 'commodity_id',
		commodity.short_name,
		commodity.group_id,
		CASE
	WHEN contract.role_id = 1 THEN
		contract.counterparty_id
	ELSE
		cpidTocsid.crcounterparty_id
	END AS 'seller',
	CASE
WHEN contract.role_id = 2 THEN
	contract.counterparty_id
ELSE
	cpidTocsid.crcounterparty_id
END AS 'buyer',
 contract.counterparty_id,
 contract.role_id,
 contract.profit_center_id,
 CASE
WHEN bl.weight IS NULL THEN
	contractresource.quantity
ELSE
	bl.weight
END AS 'quantity'
FROM
	contractresource
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT
		t.*, crid.counterparty_id AS 'crcounterparty_id'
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
						contract.counterparty_id
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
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
								contract.counterparty_id
							FROM
								contract
							INNER JOIN contractresource ON contractresource.contract_id = contract.id
							WHERE
								contract.role_id = 2
							AND contractresource.counterparty_resource IS NOT NULL
						) t2
					WHERE
						t2.counterparty_resource = t1.ci
				)
		) t
	LEFT JOIN (
		SELECT
			contractresource.id,
			contract.counterparty_id
		FROM
			contractresource
		LEFT JOIN contract ON contract.id = contractresource.contract_id
	) crid ON t.counterparty_resource = crid.id
) cpidTocsid ON cpidTocsid.ci = contractresource.id
LEFT JOIN (
	SELECT
		bl_resource_mapping.resource_id,
		SUM(ladingbill.weight) AS 'weight'
	FROM
		bl_resource_mapping
	LEFT JOIN ladingbill ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
) bl ON bl.resource_id = contractresource.id
LEFT JOIN contract ON contract.id = contractresource.contract_id
) cr ON cr.id = crf.contract_resource_id
WHERE
	crf.qp_start_time IS NULL