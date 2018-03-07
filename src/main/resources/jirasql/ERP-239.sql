ALTER TABLE `contract_resource_forcast`
ADD COLUMN `pricecenter_pro`  double NULL AFTER `quantity`,
ADD COLUMN `pricecenter_final`  double NULL AFTER `pricecenter_pro`,
ADD COLUMN `pricecenter_mtd`  double NULL AFTER `pricecenter_final`;