-- ÐÂÔö×Ö¶Î
ALTER TABLE contract_invoice ADD COLUMN `supplier_invoice_number` VARCHAR (255) NULL;

ALTER TABLE contract_invoice_history ADD COLUMN `supplier_invoice_number` VARCHAR (255) NULL;