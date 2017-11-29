-- ÐÂÔö×Ö¶Îpayment mode
ALTER TABLE contract_invoice ADD COLUMN `payment_mode_id` INT (11) NULL;

ALTER TABLE contract_invoice_history ADD COLUMN `payment_mode_id` INT (11) NULL;