SELECT
	CASE
WHEN csource.resource_ref IS NULL THEN
	contract.contract_id
ELSE
	csource.resource_ref
END AS RESOURCE_REF,
buyuser.company_name AS BUYER,
 contract.offer_confirmation_date AS CONTRACT_DATE,
 shipcse.`name` AS VESSEL_NAME,
 grades.cn_name AS GRADE,
 csource.price_short_form AS PRICE_SHORT_FORM,
 csource.quantity AS IMPORT_QTY,
 contractman.userid AS CONTRACT_MAN
FROM
	contract
INNER JOIN contractresource csource ON csource.contract_id = contract.id
LEFT JOIN company buyuser ON buyuser.id = contract.counterparty_id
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
WHERE
	contract.role_id = 2
AND contract.offer_confirmation_date BETWEEN subdate(subdate(curdate(),date_format(curdate(),'%w')-5),7)  and CURDATE() 