-- fix contract_shipment_event
INSERT INTO contract_shipment_event(contract_id, event_id, event_name, event_time, contractresource_id , create_by, dhl, bdm_id)
SELECT
	cr.contract_id, e.event_id, e.event_name, e.event_time, cr.id, e.create_by, e.dhl, e.bdm_id
from contract_shipment_event e
LEFT JOIN contract c ON c.id = e.contract_id
LEFT JOIN contractresource r ON r.id = e.contractresource_id
LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource
LEFT JOIN contract_shipment_event ie ON ie.bdm_id = e.bdm_id AND ie.contract_id <> e.contract_id
where  e.event_id = 184 AND  c.role_id = 2 AND e.bdm_id IS NOT NULL AND ie.id IS NULL;

-- fix contract_event_file
INSERT INTO contract_event_file(file_description, file_location, file_name, event_id, event_link_id, event_link_type, upload_time, upload_user, status_id) 
SELECT 
	of.file_description, of.file_location, of.file_name, e.id, e.contract_id, of.event_link_type, of.upload_time, of.upload_user, of.status_id
from contract_shipment_event e
LEFT JOIN contract_event_file f ON f.event_id = e.id
LEFT JOIN contract_shipment_event oe ON oe.bdm_id = e.bdm_id AND e.id <> oe.id
LEFT JOIN contract_event_file of ON of.event_id = oe.id
where e.event_id = 184 AND e.bdm_id IS NOT NULL AND f.id IS NULL;


