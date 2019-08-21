select cn_name,qp_month,AVG_IMPORT,MAX_IMPORT,MIN_IMPORT,BAL,SELL,AVG_SELL from
(select export_resource.cn_name,export_resource.qp_month,
ROUND(sum(rmb_import*(bl_amount-sell_qty))/sum(bl_amount-sell_qty),2) AS AVG_IMPORT,
ROUND(max(rmb_import),2) AS MAX_IMPORT , ROUND(min(rmb_import),2) AS MIN_IMPORT ,ROUND(SUM(GREATEST(bl_amount-sell_qty,0)),3) AS BAL, ROUND(SUM(sell_qty),3) AS SELL,
CASE WHEN SUM(sell_amount) = 0 THEN 0 ELSE ROUND(SUM(sell_amount)/SUM(sell_qty),2) END AVG_SELL
from
(select export.id,export.cn_name,export.rmb_import,export.qp_month, IFNULL(sum(key_amount),0) as sell_qty, IFNULL(sum(key_amount*key_value),0) as sell_amount from 
(select cr.id,commodity.cn_name,
 ROUND(ROUND(CASE WHEN crf.pricecenter_final > 30 THEN crf.pricecenter_final ELSE CASE WHEN crf.pricecenter_mtd > 30 THEN crf.pricecenter_mtd ELSE crf.pricecenter_pro END END +IFNULL(crf.freight_unit_price,0),2)*usd.rate*1.13/100,2) as rmb_import,
 case when crf.qp_end_time is not null then date_format(crf.qp_end_time,'%y%m') else substring(ccr.resource_ref,2,4) end as qp_month,
 rc.key_value,rc.key_amount
from contractresource cr  
LEFT JOIN contract c on cr.contract_id = c.id 
LEFT JOIN contractresource ccr on ccr.id = cr.counterparty_resource
LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.counterparty_resource
LEFT JOIN commodity on commodity.id = cr.commodity_id
LEFT JOIN report_comment rc on rc.report_name = 'Resource Report' AND rc.key_name = cr.id
LEFT JOIN (select max(middle_rate) as rate from rmb_usd where date in (select max(date) from rmb_usd)) usd ON 1 = 1
WHERE c.counterparty_id in (2,409,74,75,1245) AND c.role_id = 2 and commodity.group_id in(23,24,25)
AND (ccr.resource_ref like 'P19%' OR ccr.resource_ref like 'P20%' )) export group by export.id ) export_resource
LEFT JOIN (select brm.resource_id , round(sum(bl.weight),3) as bl_amount from ladingbill bl
LEFT JOIN bl_resource_mapping brm on brm.bl_id = bl.id
where brm.resource_id is not null group by brm.resource_id) bl on bl.resource_id = export_resource.id
group by export_resource.cn_name,export_resource.qp_month ) balsql 
where balsql.BAL > 0