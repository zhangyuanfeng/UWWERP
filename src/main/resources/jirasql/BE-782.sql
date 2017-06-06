ALTER TABLE company ADD supplier_code varchar(50) NULL AFTER compnay_status;

ALTER TABLE company ADD cutomer_code varchar(50) NULL AFTER compnay_status;


ALTER TABLE company_history ADD supplier_code varchar(50) NULL AFTER operation_type;

ALTER TABLE company_history ADD cutomer_code varchar(50) NULL AFTER operation_type;