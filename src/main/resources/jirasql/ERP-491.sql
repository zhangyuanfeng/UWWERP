-- fix the same ship name
UPDATE contract_shipment_event SET vessel_id = 327 WHERE vessel_id = 328;
UPDATE contract_shipment_event SET vessel_id = 122 WHERE vessel_id = 123;

UPDATE pre_insurance SET vessel_id = 327 WHERE vessel_id = 328;
UPDATE pre_insurance SET vessel_id = 122 WHERE vessel_id = 123;

DELETE FROM ship where id = 328;
DELETE FROM ship where id = 123;

-- new function
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('33', 'resourceNotFinalInvoiceView', '2', '1');

-- 