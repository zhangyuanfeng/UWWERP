-- 新增确实的Actual Results事件
INSERT INTO contract_shipment_event(contract_id, event_id, event_name, event_time, contractresource_id, create_by)
SELECT
	dde.contract_id, 136, 'Actual Results', dde.event_time, dde.contractresource_id, dde.create_by
FROM contract_shipment_event dde
LEFT JOIN contract_shipment_event are ON are.contractresource_id = dde.contractresource_id AND are.event_id = 136
WHERE dde.event_id = 173 AND are.id IS NULL;

-- 新增确实的Loading Quality事件
INSERT INTO contract_shipment_event(contract_id, event_id, event_name, event_time, contractresource_id, create_by)
SELECT
	dde.contract_id, 132, 'Loading Quality', dde.event_time, dde.contractresource_id, dde.create_by
FROM contract_shipment_event dde
LEFT JOIN contract_shipment_event are ON are.contractresource_id = dde.contractresource_id AND are.event_id = 132
WHERE dde.event_id = 18  AND are.id IS NULL
GROUP BY dde.id;
