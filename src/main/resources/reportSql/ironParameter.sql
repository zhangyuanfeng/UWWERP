select distinct a.`name` from contractresource cr
LEFT JOIN contract c on cr.contract_id = c.id 
LEFT JOIN contract_status cs on cs.id = c.status_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN (select contractresource_id,CONCAT(stage,' ',index_code) name,id,index_type_id from 
(select contractresource_id,price_index.index_code,price_index.id,price_index.index_type_id,
CASE WHEN component_value_stage like '%Load%' then 'Load' ELSE
CASE WHEN component_value_stage like '%Disport%' then 'CIQ' END END stage
from resource_component 
LEFT JOIN price_index on resource_component.component_id = price_index.id
WHERE (component_value_stage like '%Load%' OR component_value_stage like '%Disport%')
AND component_id not in (4,8,15,16) and contractresource_id is not null and value is not null and value > 0
) rc 
GROUP BY contractresource_id,index_code,stage) a on a.contractresource_id = cr.id
WHERE cs.active_resource_flag != -1 and com.group_id in (23,24,25) 
and c.role_id = 1 and a.id is not null order by a.index_type_id,a.id,a.name desc
