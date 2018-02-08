-- 资源中新增字段“人民币销售”
ALTER TABLE contractresource ADD COLUMN rmb_sales VARCHAR (255) NULL;

ALTER TABLE contractresource_history ADD COLUMN rmb_sales VARCHAR (255) NULL;

ALTER TABLE contractresource_amend ADD COLUMN rmb_sales VARCHAR (255) NULL;
