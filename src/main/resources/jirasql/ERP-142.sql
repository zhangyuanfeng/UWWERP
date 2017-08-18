ALTER TABLE `contract_payment` ADD COLUMN `payment_party` VARCHAR(255) DEFAULT NULL; 
ALTER TABLE `contract_payment_history` ADD COLUMN `payment_party` VARCHAR(255) DEFAULT NULL; 