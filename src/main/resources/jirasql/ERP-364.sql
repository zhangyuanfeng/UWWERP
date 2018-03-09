CREATE TABLE `activiti_control` (
`id`  int NOT NULL ,
`process_name`  varchar(255) NULL ,
`team_id`  int NULL ,
`flow_name`  varchar(255) NULL ,
PRIMARY KEY (`id`)
)
;

ALTER TABLE `activiti_control` ADD CONSTRAINT `FK_ACT_CONT_1` FOREIGN KEY (`team_id`) REFERENCES `company_team` (`id`);

ALTER TABLE `activiti_control`
MODIFY COLUMN `id`  int(11) NOT NULL AUTO_INCREMENT FIRST ;