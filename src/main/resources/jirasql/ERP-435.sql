-- contract
ALTER TABLE contract ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contractresource
ALTER TABLE contractresource ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contractresource ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contractresource_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contractresource_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_shipment_event
ALTER TABLE contract_shipment_event ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_shipment_event ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_shipment_event_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_shipment_event_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contractresource_price
ALTER TABLE contractresource_price ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contractresource_price ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contractresource_price_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contractresource_price_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_cost_price_detail
ALTER TABLE contract_cost_price_detail ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost_price_detail ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_cost_price_detail_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost_price_detail_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- ladingbill
ALTER TABLE ladingbill ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE ladingbill ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE ladingbill_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE ladingbill_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- bl_resource_mapping
ALTER TABLE bl_resource_mapping ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE bl_resource_mapping ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE bl_resource_mapping_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE bl_resource_mapping_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_cost_detail
ALTER TABLE contract_cost_detail ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost_detail ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_cost_detail_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost_detail_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_cost
ALTER TABLE contract_cost ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_cost_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_cost_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_invoice
ALTER TABLE contract_invoice ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_invoice_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_invoice_offset
ALTER TABLE contract_invoice_offset ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice_offset ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_invoice_offset_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice_offset_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- contract_invoice_detail
ALTER TABLE contract_invoice_detail ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice_detail ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE contract_invoice_detail_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE contract_invoice_detail_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- resource_price_qp
ALTER TABLE resource_price_qp ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE resource_price_qp ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE resource_price_qp_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE resource_price_qp_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- resource_component
ALTER TABLE resource_component ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE resource_component ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE resource_component_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE resource_component_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- resource_component_penalty
ALTER TABLE resource_component_penalty ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE resource_component_penalty ADD COLUMN `out_database_name` VARCHAR(255) NULL;

-- market_element_data
ALTER TABLE market_element_data ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE market_element_data ADD COLUMN `out_database_name` VARCHAR(255) NULL;
ALTER TABLE market_element_data_history ADD COLUMN `out_database_id` INT (11) NULL;
ALTER TABLE market_element_data_history ADD COLUMN `out_database_name` VARCHAR(255) NULL;