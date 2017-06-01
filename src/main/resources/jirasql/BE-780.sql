
alter table contract_shipment_event add create_by int(11) NULL AFTER demurrage_rate;

alter table contract_shipment_event ADD CONSTRAINT FK_SHIPMENT_14  FOREIGN KEY (create_by)  REFERENCES  user(id) ON UPDATE CASCADE;