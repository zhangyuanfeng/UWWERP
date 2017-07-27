/* 新增字段 */
ALTER TABLE `price_index` ADD COLUMN `index_full_name` varchar(255) DEFAULT NULL;

ALTER TABLE `price_index_history` ADD COLUMN `ship` int(1) DEFAULT NULL AFTER `index_code`;
ALTER TABLE `price_index_history` ADD COLUMN `index_full_name` varchar(255) DEFAULT NULL AFTER `ship`;

/* 新增字段赋值 */
UPDATE `price_index` p SET p.`index_full_name` = p.`index_name` WHERE p.`index_type_id` = 256;

/* type：商品组成, 新增字段值调整 */
UPDATE `price_index` p SET p.`index_full_name` = 'Iron' WHERE p.`index_code` = 'Fe' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Sulphur' WHERE p.`index_code` = 'S' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Phosphorus' WHERE p.`index_code` = 'P' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Aluminium' WHERE p.`index_code` = 'Al' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Silicon' WHERE p.`index_code` = 'Si' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Manganese' WHERE p.`index_code` = 'MN' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Cuprum' WHERE p.`index_code` = 'Cu' AND p.`index_type_id` = 15;
UPDATE `price_index` p SET p.`index_full_name` = 'Titanium' WHERE p.`index_code` = 'Ti' AND p.`index_type_id` = 15;

/* type：物理指标, 新增字段值调整 */
UPDATE `price_index` p SET p.`index_full_name` = CONCAT('Above ', SUBSTRING(p.`index_full_name`, 2)) 
WHERE p.`index_type_id` = 256 AND LEFT(p.`index_full_name`, 1) = '+';

UPDATE `price_index` p SET p.`index_full_name` = CONCAT('Below ', SUBSTRING(p.`index_full_name`, 2)) 
WHERE p.`index_type_id` = 256 AND LEFT(p.`index_full_name`, 1) = '-' AND LOCATE('+', p.`index_full_name`) = 0;