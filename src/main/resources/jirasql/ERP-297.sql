ALTER TABLE `bank_account_history` ADD COLUMN `account_ccy_type` INT NULL AFTER `account_no`;
ALTER TABLE `bank_account_history` ADD COLUMN `ufida_account_code` VARCHAR (255) NULL AFTER `account_type`;
ALTER TABLE `bank_account_history` ADD COLUMN `ufida_account_name` VARCHAR (255) NULL AFTER `ufida_account_code`;

ALTER TABLE `personalize_configure` ADD COLUMN `pattern` VARCHAR(255) DEFAULT NULL; 