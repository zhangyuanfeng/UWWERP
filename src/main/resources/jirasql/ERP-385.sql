CREATE TABLE lc_request (
`id`  int NOT NULL AUTO_INCREMENT ,
`resource_id`  int NULL ,
`latest_issue_date`  datetime NULL ,
`request_date`  datetime NULL ,
`update_date`  datetime NULL ,
`request_user_id`  int(255) NULL ,
`lc_price`  double NULL ,
`edit_time`  int NULL ,
PRIMARY KEY (`id`)
)
;

ALTER TABLE `lc_request` ADD CONSTRAINT `FK_LC_REQUEST_1` FOREIGN KEY (`resource_id`) REFERENCES `contractresource` (`id`);

ALTER TABLE `lc_request` ADD CONSTRAINT `FK_LC_REQUEST_2` FOREIGN KEY (`request_user_id`) REFERENCES `user` (`id`);

ALTER TABLE `lc_request`
ADD COLUMN `update_user_id`  int NULL AFTER `edit_time`;

ALTER TABLE `lc_request` ADD CONSTRAINT `FK_LC_REQUEST_3` FOREIGN KEY (`update_user_id`) REFERENCES `user` (`id`);

ALTER TABLE `lc_request`
ADD COLUMN `comment`  varchar(255) NULL AFTER `update_user_id`,
ADD COLUMN `edit_status`  int(1) NULL AFTER `comment`;
