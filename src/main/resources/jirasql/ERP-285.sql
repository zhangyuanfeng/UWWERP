UPDATE contract_shipment_event e,
(
	SELECT 
		e.id, 
		CASE 
			WHEN LOCATE('Load', s.name) = 1 AND b.loading_port IS NOT NULL THEN b.loading_port
		ELSE NULL
		END loading_port,
		CASE 
			WHEN LOCATE('Load', s.name) = 0 AND d.port_id IS NOT NULL THEN d.port_id
		ELSE NULL
		END unloading_port

	FROM contract_shipment_event e
	LEFT JOIN item i on i.id = e.event_id
	LEFT JOIN item s on s.id = e.subevent_type
	LEFT JOIN contractresource r on r.id = e.contractresource_id
	LEFT JOIN (
		-- 取资源的提单装港港口，进口出口资源都有
		SELECT m.resource_id, l.loading_port
		FROM ladingbill l
		LEFT JOIN bl_resource_mapping m on m.bl_id = l.id
		GROUP BY m.resource_id
	)b on b.resource_id = r.id
	LEFT JOIN (
		-- 取资源的宣港卸港港口,只有出口资源采用
		SELECT d.resource_id, d.port_id
		FROM disport_declaration d
		GROUP BY d.resource_id
	)d on d.resource_id = r.id
	-- 修复船移动事件
	where i.name = 'Vessel Movement' 
)r
SET e.port_of_loading = r.loading_port, e.port_of_unloading =r.unloading_port
where e.id = r.id