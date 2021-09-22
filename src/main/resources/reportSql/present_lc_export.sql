select DISTINCT lc.lc_reference 'LC_NO',scc.company_name 'CUSTOMER',bcr.resource_ref 'RESOURCE',lc.lc_date 'LC_DATE',bcc.company_name 'IMPORT_BANK',
CASE WHEN lc.presentation_stage = 'Est submit to bank at' OR lc.presentation_stage = 'Submitted at' OR lc.presentation_stage = 'Clean at' THEN
Concat(lc.presentation_stage," ",date_format(lc.presentation_date,'%y%m%d'))
ELSE lc.presentation_stage END 'PRESENTATION',lc.dhl_no 'DHL',lc.presentation_comment 'OTHER', IFNULL(cef.userid,ceflc.userid) 'PRESENTER' 
from 
letterofcredit lc
LEFT JOIN lc_resource_mapping lrp on lrp.lc_id = lc.id
LEFT JOIN contractresource cr on cr.id = lrp.resource_id
LEFT JOIN contract c on c.id = cr.contract_id
LEFT JOIN (select `user`.userid,cef.event_link_id  from contract_event_file cef 
LEFT JOIN `user` on cef.upload_user = `user`.id
where  cef.event_link_type = 'Contract' AND cef.attachment_type = 407 group by cef.event_link_id  ) cef on cef.event_link_id = c.id  
LEFT JOIN (select `user`.userid,cef.event_link_id  from contract_event_file cef 
LEFT JOIN `user` on cef.upload_user = `user`.id
where  cef.event_link_type = 'LC' AND cef.attachment_type = 407 group by cef.event_link_id  ) ceflc on ceflc.event_link_id = lc.id  
LEFT JOIN contractresource bcr on bcr.id = cr.counterparty_resource
LEFT JOIN lc_resource_mapping blrp on blrp.resource_id = bcr.id
LEFT JOIN letterofcredit blc on blc.id = blrp.lc_id
LEFT JOIN contract bc on bc.id = bcr.contract_id
LEFT JOIN company scc on scc.id = c.regard_counterparty_id
LEFT JOIN company bcc on bcc.id = blc.issue_bank_id
WHERE 
lc.imported = 'Export' and lc.status_id = 121 AND c.profit_center_id  NOT IN (27,34) 
and (lc.dhl_no is null OR lc.dhl_no = '' OR lc.presentation_stage is null OR lc.presentation_stage != 'Courier Out' OR  DATEDIFF(CURDATE(),lc.update_time) < 1 )