-- ERP-528
INSERT INTO `function_menu_def`(`menu_view_name`,`level`,`basic_function`) VALUES ('notPreInsuredContract', 2, 1);

-- ERP-526
-- ALTER TABLE `contract_invoice` ADD COLUMN `payment_due_date` DATE NULL;

-- ERP-524
ALTER TABLE `contractresource` ADD COLUMN `disport_rate` DOUBLE NULL;
ALTER TABLE `contractresource_amend` ADD COLUMN `disport_rate` DOUBLE NULL;
ALTER TABLE `contractresource_history` ADD COLUMN `disport_rate` DOUBLE NULL;

-- ERP-522
ALTER TABLE`contract_shipment_event` MODIFY COLUMN `event_time` DATETIME;

-- ERP-523
INSERT INTO `function_menu_def`(`menu_view_name`,`level`,`basic_function`) VALUES ('vesselMovementView', 2, 1);