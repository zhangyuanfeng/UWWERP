INSERT INTO item_group (`group_name`, `group_desc`) VALUES ('Email Receiver', '电子邮件接收者');

INSERT INTO item (`group_id`, `name`, `description`)
SELECT id , 'Default Receiver', 'xieminling@psu.com.sg'
FROM item_group 
WHERE group_name = 'Email Receiver';

INSERT INTO item (`group_id`, `name`, `description`)
SELECT id , 'Insurance Receiver', 'xieminling@psu.com.sg'
FROM item_group 
WHERE group_name = 'Email Receiver';

INSERT INTO item (`group_id`, `name`, `description`) 
SELECT id , 'Vessel Info','报船事件中船资料'
FROM item_group g
WHERE  group_name = 'Attachment Type';

DROP TABLE IF EXISTS `email_log`;
CREATE TABLE `email_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `send_user` varchar(11) DEFAULT NULL,
  `send_time` datetime DEFAULT NULL,
  `link_id` int(11) DEFAULT NULL,
  `link_type` varchar(255) DEFAULT NULL,
  `subject` varchar(255) DEFAULT NULL,
  `content` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
);