-- 添加字段来标记在Aproved后Issue前是否修改过该LC
ALTER TABLE `letterofcredit` ADD COLUMN `edit_times` int(11) NULL DEFAULT 0 ;
ALTER TABLE `letterofcredit_copy` ADD COLUMN `edit_times` int(11) NULL DEFAULT 0 ;
ALTER TABLE `letterofcredit_history` ADD COLUMN `edit_times` int(11) NULL DEFAULT 0 ;