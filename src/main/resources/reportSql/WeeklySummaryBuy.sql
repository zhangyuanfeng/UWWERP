SELECT
	CASE
WHEN csource.resource_ref IS NULL THEN
	contract.contract_id
ELSE
	csource.resource_ref
END AS RESOURCE_REF,
 /*CASE
WHEN contractperson.contractperson_counterparty_resource = csource.id THEN
	contractperson.username
END AS SELLER,*/
selluser.company_name AS SELLER,
 item.`name` AS CONTRACT_TYPE,
 contract.offer_confirmation_date AS CONTRACT_DATE,
 shipcse.`name` AS VESSEL_NAME,
 grades.cn_name AS GRADE,
 csource.price_short_form AS PRICE_SHORT_FORM,
 csource.quantity AS IMPORT_QTY,
 contractman.userid AS CONTRACT_MAN
FROM
	contract
INNER JOIN contractresource csource ON csource.contract_id = contract.id
LEFT JOIN item ON item.id = contract.contract_type_id
LEFT JOIN company selluser ON selluser.id = contract.counterparty_id
LEFT JOIN `user` contractman ON contractman.id=contract.operation_user_id
LEFT JOIN (
	SELECT
		commodity.cn_name,
		contract_id
	FROM
		contractresource
	INNER JOIN commodity ON commodity_id = commodity.id
	GROUP BY
		contract_id
) AS grades ON grades.contract_id = contract.id
LEFT JOIN (
	SELECT DISTINCT
		cse.contract_id,
		ship.`name`
	FROM
		ship
	INNER JOIN contract_shipment_event cse ON ship.id = cse.vessel_id
	GROUP BY
		cse.contract_id
) AS shipcse ON contract.id = shipcse.contract_id
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				contract.id AS contractperson_contractid,
				CASE contract.role_id
			WHEN 2 THEN
				'Y'
			ELSE
				'N'
			END AS contractperson_role_id,
			contractresource.id AS ci,
			contractresource.counterparty_resource AS contractperson_counterparty_resource,
			contractresource.resource_ref AS contractperson_resource_ref,
			contractresource.price_short_form AS contractperson_price_short_from,
			contract.counterparty_id,
			`user`.userid AS username,
			contractresource.price_short_form AS buyPSF
		FROM
			contract
		INNER JOIN contractresource ON contractresource.contract_id = contract.id
		LEFT JOIN `user` ON `user`.id = contract.counterparty_id
		) t1
	LEFT JOIN contractresource ON t1.contractperson_counterparty_resource = contractresource.id
	WHERE
		EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						contract.id AS contractperson_contractid,
						CASE contract.role_id
					WHEN 2 THEN
						'Y'
					ELSE
						'N'
					END AS contractperson_role_id,
					contractresource.id AS ci,
					contractresource.price_short_form AS contractperson_price_short_from,
					contractresource.counterparty_resource contractperson_counterparty_resource,
					contractresource.resource_ref AS contractperson_resource_ref,
					contract.counterparty_id,
					`user`.userid AS username,
					contractresource.price_short_form AS buyPSF
				FROM
					contract
				INNER JOIN contractresource ON contractresource.contract_id = contract.id
				LEFT JOIN `user` ON `user`.id = contract.counterparty_id
				) t2
			WHERE
				t1.contractperson_counterparty_resource = t2.ci
		)
) AS contractperson ON contractperson.contract_id = contract.id
WHERE
	contract.role_id = 1 
AND contract.offer_confirmation_date BETWEEN subdate(subdate(curdate(),date_format(curdate(),'%w')-5),7)  and CURDATE() 