SELECT DISTINCT
	cr_ref.resource_ref AS 'Res_No.',
	contractall.counterparty_name AS 'Crt_Party',
 contractresource.ship AS 'Vesl',
bls.issue_weight,
CASE WHEN h2o.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	ROUND(bls.issue_weight * (1 - h2o.h2o / 100),3)
ELSE  CASE
WHEN h2oL.h2o IS NOT NULL
AND bls.issue_weight IS NOT NULL THEN
	ROUND(IFNULL(bls.issue_weight,contractresource.quantity) * (1 - h2oL.h2o / 100),3)
ELSE
	bls.issue_weight
END END AS 'Qty(DMT)',
 contractresource.price_short_form AS 'Price',
 crf.pricecenter_pro AS 'Pro_Price',
 CASE WHEN crf.pricecenter_mtd IS NOT NULL AND crf.pricecenter_mtd > 10  THEN
	crf.pricecenter_mtd ELSE crf.current_mtd 
END AS 'MTD_Price',
 crf.pricecenter_final AS 'Final_Price',
ROUND(CASE WHEN final.invoice_status_id in (61,62) THEN  final.amount ELSE
 ROUND((
	(
		CASE
		WHEN crf.pricecenter_final > 10 THEN
			crf.pricecenter_final
		WHEN crf.pricecenter_mtd > 10 THEN
			crf.pricecenter_mtd
		ELSE
			crf.final_unit_price
		END - crf.pricecenter_pro) * (IFNULL(bls.issue_weight,contractresource.quantity) * (1 - IFNULL(h2o.h2o,h2oL.h2o) / 100))
),2) END,2) AS 'Est_Final',item.`name` as finalStatus,contractall.regardAs,pa.amount paAmount,pa.`status` paStatus, crf.qp_start_time,crf.qp_end_time
FROM
	contractresource
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract.id,
		contract.contract_id,
		contract.status_id,
		contract.role_id,
		company_team.team_name AS 'Profit_Center',
		company.company_name AS 'counterparty_name',
		regardCompany.company_name AS 'regardAs',
		item.`name` AS 'Crt_Type'
	FROM
		contract
	LEFT JOIN company ON company.id = contract.counterparty_id
	LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN company AS regardCompany ON regardCompany.id = contract.regard_counterparty_id
	LEFT JOIN item on item.id = contract.contract_type_id
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
	SELECT
		issue_date,
		SUM(weight) AS issue_weight,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id /*H2O*/
LEFT JOIN (
	SELECT
		t.contractresource_id,
		AVG(t.`value`) AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like '%|Load|%')
		) t
	GROUP BY
		t.contractresource_id
) h2o ON h2o.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		t.contractresource_id,
		AVG(t.`value`) AS 'h2o'
	FROM
		(
			SELECT
				rc.contractresource_id,
				rc.`value`
			FROM
				resource_component rc
			WHERE
				rc.component_id = 9 AND (rc.component_value_stage like 'Contract Value')
		) t
	GROUP BY
		t.contractresource_id
) h2oL ON h2oL.contractresource_id = contractresource.id
LEFT JOIN (
select contractresource_id,invoice_status_id, ROUND(SUM(amount*CASE WHEN payment_role = 192 THEN 1 ELSE -1 END),2) amount from
(select distinct ci.payment_role,ci.amount,ci.invoice_status_id,contract_cost.contractresource_id from contract_invoice ci
		LEFT JOIN contract_invoice_detail ON ci.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id 
WHERE ci.invoice_type_id = 156 AND ci.invoice_status_id IN (61,62, 63, 64) and contractresource_id is not null ) final_invoice group by contractresource_id
) final ON final.contractresource_id = contractresource.id
LEFT JOIN (
select contractresource_id,item.`name` status, ROUND(SUM(amount*CASE WHEN payment_role = 192 THEN 1 ELSE -1 END),2) amount from
(select distinct ci.payment_role,ci.amount,ci.invoice_status_id,contract_cost.contractresource_id 
from contract_invoice ci
LEFT JOIN contract_invoice_detail ON ci.id = contract_invoice_detail.invoice_id
LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id 
WHERE ci.invoice_type_id = 155 AND ci.invoice_status_id IN (61,62, 63, 64) and contractresource_id is not null ) pa_invoice
LEFT JOIN item on item.id = pa_invoice.invoice_status_id
 group by contractresource_id
) pa ON pa.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		cr.id,
		contractresource.resource_ref
	FROM
		contractresource
	INNER JOIN contractresource cr ON cr.counterparty_resource = contractresource.id
) cr_ref ON cr_ref.id = contractresource.id
LEFT JOIN item on item.id = final.invoice_status_id
WHERE
	contractall.role_id = 2 AND contractall.status_id != 8 AND contractall.status_id != 24 AND contractall.status_id != 25 AND contractall.status_id != 11 
 AND (final.invoice_status_id not in (63,64) or final.invoice_status_id is null )
 AND contractall.regardAs IN ('瑞钢联','瑞冶联','点钢仙游','东铭矿业','东铭','Fujian Diangang Technology Co.,Ltd','点钢','点钢科技','JINGDIAN (Regards)','东铭红一','山东物泊科技有限公司','新东联',
'瑞钢联（福建）国际贸易有限公司')
AND cr_ref.resource_ref is not null AND (cr_ref.resource_ref like 'P2%' OR cr_ref.resource_ref like 'BP2%') AND crf.pricecenter_pro is not null