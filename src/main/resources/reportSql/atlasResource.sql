select DISTINCT ct.team_name as profit_center, cr.resource_ref,
cr.ship ,cp.company_name,
IFNULL(bls.issue_weight,cr.quantity) weight,
are.`month`,are.est_price price, cr.price_short_form price_short_form
from 
atlas_resource_est are
LEFT JOIN contractresource cr on are.resource_id = cr.id
LEFT JOIN contract c on c.id = cr.contract_id
LEFT JOIN company cp on cp.id = c.counterparty_id
LEFT JOIN company_team ct on ct.id = c.profit_center_id
LEFT JOIN (
	SELECT
		issue_date,
		SUM(ladingbill.weight) issue_weight,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = cr.id
where DATE_ADD(CONCAT(are.`month`,"-01"),INTERVAL 1 MONTH) > now()