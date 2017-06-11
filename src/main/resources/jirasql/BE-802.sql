-- contract_cost_detail
ALTER TABLE `contract_cost_detail`
ADD COLUMN `uom_type` int NULL;

ALTER TABLE `contract_cost_detail`
ADD COLUMN `value_precision` int NULL;

ALTER TABLE `contract_cost_detail`
ADD COLUMN `price_type` int NULL;

ALTER TABLE contract_cost_detail DROP FOREIGN KEY contract_cost_detail_ibfk_1;
ALTER TABLE contract_cost_detail DROP COLUMN resource_price_id;

-- contract_cost_detail_history
ALTER TABLE `contract_cost_detail_history`
ADD COLUMN `uom_type` int NULL;

ALTER TABLE `contract_cost_detail_history`
ADD COLUMN `value_precision` int NULL;

ALTER TABLE `contract_cost_detail_history`
ADD COLUMN `price_type` int NULL;