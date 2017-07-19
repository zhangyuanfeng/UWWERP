ALTER TABLE `letterofcredit_history`
ADD COLUMN `amend_no`  varchar(255) NULL AFTER `available_by_bank`;
ALTER TABLE `letterofcredit_history`
ADD COLUMN `settlement_times`  int(11) NULL AFTER `amend_no`;

ALTER TABLE `letterofcredit_copy`
ADD COLUMN `amend_no`  varchar(255) NULL ;

ALTER TABLE `letterofcredit_copy`
ADD COLUMN `settlement_times`  int(11) NULL;