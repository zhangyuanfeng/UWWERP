INSERT INTO item_group (`group_name`, `group_desc`) VALUES ('Email Receiver', '电子邮件接收者');

INSERT INTO item (`group_id`, `name`, `description`)
SELECT id , 'Default Receiver', 'songyong@mysteelsoft.com.cn'
FROM item_group 
WHERE group_name = 'Email Receiver';

INSERT INTO item (`group_id`, `name`, `description`) 
SELECT id , 'Vessel Info','报船事件中船资料'
FROM item_group g
WHERE  group_name = 'Attachment Type';
