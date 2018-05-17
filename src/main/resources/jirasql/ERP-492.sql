-- 新增权限
INSERT INTO function_menu_def (`id`, `menu_view_name`, `level`, `basic_function`) VALUES ('36', 'returnBLView', '2', '1');

-- 新增字段
ALTER TABLE contract_shipment_event ADD COLUMN bdm_id int(11) DEFAULT NULL;

ALTER TABLE disport_declaration ADD COLUMN memo VARCHAR(255) DEFAULT NULL;