ALTER TABLE resource_component_penalty ADD COLUMN adjust_unit DOUBLE;

ALTER TABLE resource_component_penalty ADD COLUMN adjust_factor_price DOUBLE;

ALTER TABLE resource_component_penalty ADD COLUMN adjust_factor_unit INT;

ALTER TABLE resource_component_penalty ADD COLUMN greater_include bit;

ALTER TABLE resource_component_penalty ADD COLUMN less_include bit;