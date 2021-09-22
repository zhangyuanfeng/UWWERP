select cr.resource_ref contractResourceRef, c.contract_id contractRef,cn.company_name_cn regardAs, cs.status_name contractStatus, cr.price_short_form priceShort,
cr.ship vessel, case when lcs.company_name is not null then lcs.company_name else cm.company_name end beneficiary,
lcr.request_date requestDate,lcr.update_date updateDate, lcs.`name` lcStatus, lcr.lc_price requestPrice, 
case when lcr.latest_issue_date is not null then DATE_FORMAT(lcr.latest_issue_date,'%Y-%m-%d') else
case when crf.lc_due_date is not null then DATE_FORMAT(crf.lc_due_date,'%Y-%m-%d') else 
case when c.payment_due_date is not null then 'Event Not Happen' else '' end end end latestDate, crf.pro_price estLCAmount,
case when u.userid is not null then u.userid ELSE
case when com.description in ('力拓澳洲','FMG澳洲','BHP澳洲','锰矿') then 'huyong' else 'claudettechong' end end picName, rc_pic.key_comment picCmmt, rc_ctr.key_comment contractCmmt , rc_check.key_comment checkerCmmt,
CASE WHEN cr.laycan_start_date IS NOT NULL THEN
	TRIM(
		CONCAT(
			DATE_FORMAT(
				cr.laycan_start_date,
				'%y%m%d'
			),
			'-',
			DATE_FORMAT(
				cr.laycan_end_date,
				'%y%m%d'
			)
		)
	)
ELSE
	TRIM(
		DATE_FORMAT(
			cr.latest_shipment_date,
			'%y%m%d'
		)
	)
END AS 'laycan',
IFNULL(lci.qunatity,cr.quantity) AS qty
from contractresource cr
LEFT JOIN commodity com on cr.commodity_id = com.id
LEFT JOIN contract c on cr.contract_id = c.id
LEFT JOIN company cn on cn.id = c.regard_counterparty_id
LEFT JOIN contract_status cs on cs.id = c.status_id
LEFT JOIN 
(select lrm.resource_id,lc.status_id,lrm.qunatity from letterofcredit lc
LEFT JOIN lc_resource_mapping lrm on lc.id = lrm.lc_id
WHERE lc.status_id IN (121,122,150,254,378,540) group by lrm.resource_id
) lci on lci.resource_id = cr.id
LEFT JOIN
(select lrm.resource_id,item.`name`,cm.company_name,lc.create_by from letterofcredit lc
LEFT JOIN lc_resource_mapping lrm on lc.id = lrm.lc_id
LEFT JOIN company cm on cm.id = lc.counterparty_id 
LEFT JOIN item on item.id = lc.status_id
WHERE lc.status_id IN (43,44,45,46,148,151) group by lrm.resource_id
) lcs on lcs.resource_id = cr.id
LEFT JOIN company cm on cm.id = c.ship_counterparty_id
LEFT JOIN lc_request lcr on lcr.resource_id = cr.id 
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id
LEFT JOIN `user` u on u.id = lcs.create_by
LEFT JOIN 
(select key_value,key_name,key_comment from report_comment 
where report_name = 'LC Need' ) rc_pic  on rc_pic.key_name = CONCAT("pic",cr.resource_ref)
LEFT JOIN 
(select key_value,key_name,key_comment from report_comment 
where report_name = 'LC Need' ) rc_ctr  on rc_ctr.key_name = CONCAT("ctr",cr.resource_ref)
LEFT JOIN 
(select key_value,key_name,key_comment from report_comment 
where report_name = 'LC Need' ) rc_check  on rc_check.key_name = CONCAT("check",cr.resource_ref)
where  c.role_id = 1 AND c.profit_center_id != 41 AND c.profit_center_id != 42
AND ( cs.id in (1,3,4,5,6,11,14,15,17,18))
AND c.payment_term_id in (12,277)
AND lci.status_id is null 