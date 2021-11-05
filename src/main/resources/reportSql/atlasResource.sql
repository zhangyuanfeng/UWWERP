select DISTINCT ct.team_name as profit_center, cr.resource_ref,
cr.ship ,cp.company_name,
IFNULL(bls.issue_weight,cr.quantity) weight,
 CASE
WHEN load_para.load_h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	ROUND(bls.issue_weight * (1 - load_para.load_h2o / 100),3)
ELSE  CASE
WHEN contract_para.h2o IS NOT NULL THEN
	ROUND(IFNULL(bls.issue_weight,cr.quantity) * (1 - contract_para.h2o / 100),3)
END END AS 'Qty(DMT)',
are.`month`,are.est_price price, cr.price_short_form price_short_form,
 crf.pricecenter_pro AS 'Pro_Price',
	CASE WHEN crf.pricecenter_pro > 10 THEN
  ROUND(( are.est_price * (
		IFNULL(bls.issue_weight,cr.quantity) * (1 - IFNULL(load_para.load_h2o,contract_para.h2o)/ 100)
	) - (crf.pricecenter_pro*IFNULL(bls.issue_weight,cr.quantity)*(1 - IFNULL(load_para.load_h2o,contract_para.h2o) / 100))
),2) ELSE null end AS 'Est_PA'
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
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id
LEFT JOIN load_para on load_para.counterparty_resource = cr.id
LEFT JOIN contract_para ON contract_para.counterparty_resource = cr.id
where DATE_ADD(CONCAT(are.`month`,"-01"),INTERVAL 2 MONTH) > now()