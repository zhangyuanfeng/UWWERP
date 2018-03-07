CREATE TABLE `inv_posting_entry` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `doc_type` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `inv_date` date DEFAULT NULL,
  `inv_no` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `resource_no` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `role_id` int(11) DEFAULT NULL,
  `customer_code` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `vendor_code` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `inv_type` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `vessel` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `description` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `ccy` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `exchange_rate` double DEFAULT NULL,
  `original_amt` double DEFAULT NULL,
  `original_tax_amt` double DEFAULT NULL,
  `original_amt_ex_tax` double DEFAULT NULL,
  `local_amt` double DEFAULT NULL,
  `local_tax_amt` double DEFAULT NULL,
  `local_amt_ex_tax` double DEFAULT NULL,
  `bl_quantity` double DEFAULT NULL,
  `arap_account` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `tax_account` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `opposite_account` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `phase` int(11) DEFAULT NULL,
  `ex_inv_no` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `ex_inv_amt` double DEFAULT NULL,
  `action` varchar(255) COLLATE utf8_bin NOT NULL,
  `post_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `post_flag` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=910 DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE `fin_posting_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `run_start_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `run_end_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `target_date` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `posting_type` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE `payrec_posting_entry` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `doc_type` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `payrec_date` date DEFAULT NULL,
  `payrec_no` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `resource_no` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `role_id` int(11) DEFAULT NULL,
  `customer_code` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `vendor_code` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `inv_type` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `vessel` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `description` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `ccy` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `exchange_rate` double DEFAULT NULL,
  `original_amt` double DEFAULT NULL,
  `local_amt` double DEFAULT NULL,
  `account` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `opposite_account` varchar(255) COLLATE utf8_bin DEFAULT NULL,
  `action` varchar(255) COLLATE utf8_bin NOT NULL,
  `post_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `post_flag` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=375 DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

insert into item (group_id,name,description) values (20,'Quality Adjustment','Quality Adjustment');
insert into item (group_id,name,description) values (20,'Freight Adjustment','Freight Adjustment');
insert into item (group_id,name,description) values (20,'Freight Rebate','Freight Rebate');
insert into item (group_id,name,description) values (20,'Price Adjustment','Price Adjustment');
insert into item (group_id,name,description) values (20,'Freight Balance','Freight Balance');
insert into item (group_id,name,description) values (20,'Freight Initial Revised','Freight Initial Revised');

update item set name = 'L/C(at sight)' where name = 'L/C(at signt)';
ALTER table trust_receipt add COLUMN contract_payment_id int;
ALTER table trust_receipt add CONSTRAINT trust_receipt_contract_payment_fk FOREIGN KEY (contract_payment_id) REFERENCES contract_payment(id);