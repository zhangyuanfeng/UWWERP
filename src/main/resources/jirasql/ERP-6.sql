alter table arrival_notice change column last_payment_date payment_due_date datetime;
alter table resource_component change column component_name component_value_stage VARCHAR(255);
alter table resource_component_history change column component_name component_value_stage VARCHAR(255);
