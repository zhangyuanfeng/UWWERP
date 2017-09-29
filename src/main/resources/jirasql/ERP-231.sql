ALTER TABLE `long_term_contract_commodity`
ADD COLUMN `quantity`  double NULL AFTER `commodity_id`;

ALTER TABLE `long_term_contract_commodity_history`
ADD COLUMN `quantity`  DOUBLE NULL AFTER `commodity_id`;