ALTER TABLE `contractresource_price`
ADD COLUMN `is_floor_price`  bit NULL AFTER `value_precision`;

ALTER TABLE `contractresource_price_amend`
ADD COLUMN `is_floor_price`  bit NULL AFTER `value_precision`;

ALTER TABLE `contractresource_price_history`
ADD COLUMN `is_floor_price`  bit NULL AFTER `value_precision`;


ALTER TABLE `contractresource`
ADD COLUMN `basis_port_id`  int(11) NULL AFTER `incoterms_id`;

ALTER TABLE `contractresource_amend`
ADD COLUMN `basis_port_id`  int(11) NULL AFTER `incoterms_id`;

ALTER TABLE `contractresource_history`
ADD COLUMN `basis_port_id`  int(11) NULL AFTER `incoterms_id`;