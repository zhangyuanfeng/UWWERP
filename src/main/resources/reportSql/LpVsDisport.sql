select distinct cr.resource_ref,loadport.shortname 'loadport',disport.shortname 'disport',dd.quantity as 'lpWMT', ROUND(dd.quantity*(100-lp_water.value)/100,3) as 'lqDMT',
lp_water.`value` as 'lpWater',lp_fe.`value` as 'lpFe',lp_si.`value` as 'lpSi',lp_al.`value` as 'lpAl',lp_s.`value` as 'lpS',lp_p.`value` as 'lpP' , 
ciq_wmt.`value` as 'ciqWMT', ROUND(ciq_wmt.`value`*(100-ciq_water.value)/100,3) as 'ciqDMT', 
ciq_water.value as 'ciqWater', ciq_fe.`value` as 'ciqFe', ciq_si.`value` as 'ciqSi', ciq_al.`value` as 'ciqAl', ciq_s.`value` as 'ciqS',ciq_p.`value` as 'ciqP'
 from contractresource cr
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 9
group by contractresource_id, component_id ) lp_water on cr.id = lp_water.contractresource_id
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 2
group by contractresource_id, component_id ) lp_fe on cr.id = lp_fe.contractresource_id
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 12
group by contractresource_id, component_id ) lp_si on cr.id = lp_si.contractresource_id
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 11
group by contractresource_id, component_id ) lp_al on cr.id = lp_al.contractresource_id
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 3
group by contractresource_id, component_id ) lp_s on cr.id = lp_s.contractresource_id
LEFT JOIN (select contractresource_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is null and bl_id is not null and component_id = 10
group by contractresource_id, component_id ) lp_p on cr.id = lp_p.contractresource_id
LEFT JOIN contract on contract.id = cr.contract_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 9
group by contractresource_id,dd_id, component_id ) ciq_water on cr.id = ciq_water.contractresource_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 2
group by contractresource_id,dd_id, component_id ) ciq_fe on cr.id = ciq_fe.contractresource_id and ciq_water.dd_id = ciq_fe.dd_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 12
group by contractresource_id,dd_id, component_id ) ciq_si on cr.id = ciq_si.contractresource_id and ciq_water.dd_id = ciq_si.dd_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 11
group by contractresource_id,dd_id, component_id ) ciq_al on cr.id = ciq_al.contractresource_id and ciq_water.dd_id = ciq_al.dd_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 3
group by contractresource_id,dd_id, component_id ) ciq_s on cr.id = ciq_s.contractresource_id and ciq_water.dd_id = ciq_s.dd_id
LEFT JOIN (select contractresource_id,dd_id, component_id, round(avg(value),4) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 10
group by contractresource_id,dd_id, component_id ) ciq_p on cr.id = ciq_p.contractresource_id and ciq_water.dd_id = ciq_p.dd_id
LEFT JOIN (select contractresource_id,dd_id,component_id, round(sum(value),0) value from (select contractresource_id,dd_id,bl_id, component_id, round(avg(value),0) value from resource_component 
where dd_id is not null and bl_id is not null and event_id is null and component_id = 4
group by contractresource_id,dd_id, component_id,bl_id ) ciq_bl_wmt group by contractresource_id,dd_id, component_id  ) ciq_wmt on cr.id = ciq_p.contractresource_id and ciq_water.dd_id = ciq_wmt.dd_id
LEFT JOIN disport_declaration dd ON dd.id =  ciq_water.dd_id
LEFT JOIN `port` disport on  disport.id = dd.port_id
LEFT JOIN commodity on commodity.id = cr.commodity_id
LEFT JOIN (select brm.resource_id,`port`.shortname from bl_resource_mapping brm
LEFT JOIN ladingbill lb on brm.bl_id = lb.id
LEFT JOIN `port` on `port`.id = lb.loading_port group by brm.resource_id) loadport on loadport.resource_id = cr.id
WHERE contract.status_id NOT IN (8,12,24,25) and contract.role_id = 1 and dd.port_id is not null and commodity.group_id in (23,24,25)

