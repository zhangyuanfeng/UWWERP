delete from resource_component_penalty;

delete from lc_request;

delete from resource_component;

delete from resource_component_history;

delete from resource_price_qp;

delete from resource_price_qp_amend;

delete from resource_price_qp_history;

delete from trust_receipt;

delete from trust_receipt_history;

delete from pre_insurance;

delete from pre_insurance_history;

delete from payrec_posting_entry;

delete from notice_debet_detail;

delete from notice_debet;

delete from notice_debet_detail_history;

delete from notice_debet_history;

delete from loi_detail;

delete from loi;

delete from loi_detail_history;

delete from loi_detail;

delete from insurance;

delete from insurance_history;

delete from arrival_notice;

delete from contract_payment_detail;

delete from contract_payment;

delete from contract_invoice_detail;

delete from contract_invoice_offset;

delete from contract_invoice;

delete from contract_invoice_detail_history;

delete from contract_invoice_offset_history;

delete from contract_invoice_history;

delete from contract_cost_detail;

delete from contract_cost_detail_history;

delete from contract_cost;

delete from contract_cost_detail;

delete from contract_confirmed_transfer;

delete from email_log;

delete from bl_transfer_detail;

delete from bl_transfer_detail_history;

delete from bl_transfer_mapping;

delete from bl_transfer_history;

delete from bl_transfer;

delete from contract_event_file;

delete from bl_disport_mapping;

delete from bl_disport_mapping_history;

delete from lc_resource_mapping;

delete from lc_resource_mapping_copy;

delete from lc_resource_mapping_history;

delete from disport_declaration;

delete from disport_declaration_history;

delete from bl_mapping;

delete from bl_pool;

delete from bl_mapping_history;

delete from bl_pool_history;

delete from bl_resource_mapping;

delete from bl_resource_mapping_history;

delete from ladingbill;

delete from ladingbill_history;

delete from letterofcredit_copy;

delete from letterofcredit_history;

delete from letterofcredit;

delete from contract_cost_price_detail;

delete from contract_cost_price_detail_history;

delete from contractresource_price_amend;

delete from contractresource_price_history;

delete from contractresource_price;

delete from contractresource_amend;

update contractresource set counterparty_resource = null;

delete from contract_resource_forcast;

delete from contract_shipment_info;

delete from contract_shipment_event;

delete from contractresource;

delete from contractresource_history;

delete from contract_amend;

delete from contract;

delete from contract_history;

delete from long_term_contract_commodity;

delete from long_term_contract_commodity_history;

delete from long_term_contract_amend;

delete from long_term_contract;

delete from long_term_contract_history;

delete from contract_sequence;